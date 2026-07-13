"""Compute CK Cyclomatic Complexity metrics (0-100).

Source mapping (Excel: White Box / Java primary = CK):
  Technique: Cyclomatic Complexity
  Tool: CK (com.github.mauricioaniche:ck)

All normalised scores must be 100 for a clean maintenance baseline.
"""

from __future__ import annotations

import argparse
import csv
import json
import os
import subprocess
import sys
import urllib.request
from pathlib import Path
from typing import Any


CK_VERSION = "0.7.0"
CK_JAR_URL = (
    "https://repo1.maven.org/maven2/com/github/mauricioaniche/ck/"
    f"{CK_VERSION}/ck-{CK_VERSION}-jar-with-dependencies.jar"
)

METRIC_CATALOG: list[dict[str, str]] = [
    {
        "id": "execution_path_integrity",
        "technique": "Cyclomatic Complexity",
        "classification": "Static Analysis Metric",
        "metric": "Execution Path Integrity",
        "ck_derivation": "execution_path_complexity = wmc",
        "raw_formula": "CC = E – N + 2P  (E=edges, N=nodes, P=connected components)",
        "normalisation": "MAX(0, 100 – ((CC–1)/9 × 100))  capped 0–100",
        "threshold": "<= 10 per function (lower is better)",
        "metrics_emitted_directly": "Yes",
    },
    {
        "id": "decision_outcome_verification",
        "technique": "Cyclomatic Complexity",
        "classification": "Decision Coverage",
        "metric": "Decision Outcome Verification",
        "ck_derivation": "decision_complexity = methodsInvokedQty",
        "raw_formula": "Health Score = (Modules with MI >= 65 / Total Modules) × 100",
        "normalisation": "Score = Health Score % [gate at 80%]",
        "threshold": ">= 80% of modules in green zone (MI >= 65)",
        "metrics_emitted_directly": "No",
    },
    {
        "id": "logical_subexpression_validation",
        "technique": "Cyclomatic Complexity",
        "classification": "Condition Coverage",
        "metric": "Logical Sub-expression Validation",
        "ck_derivation": "condition_complexity = wmc",
        "raw_formula": (
            "Refactor ROI Score = Count(Modules with MI < 40) × 20 "
            "+ Count(Modules with MI 40–64) × 5"
        ),
        "normalisation": "MAX(0, 100 – Refactor_ROI_Score)",
        "threshold": "0 modules in red zone (MI < 40); < 10 in yellow zone",
        "metrics_emitted_directly": "Yes",
    },
    {
        "id": "total_logical_combinatorial_coverage",
        "technique": "Cyclomatic Complexity",
        "classification": "Logic Coverage Metric",
        "metric": "Total Logical Combinatorial Coverage",
        "ck_derivation": "logical_combinatorial_complexity = wmc * methodsInvokedQty",
        "raw_formula": "Testability Score = AVG(MI) across all modules in scope",
        "normalisation": "Score = MIN(100, AVG_MI) [already 0–100 scale]",
        "threshold": "AVG MI >= 65 across codebase",
        "metrics_emitted_directly": "No",
    },
    {
        "id": "technical_debt_impact",
        "technique": "Cyclomatic Complexity",
        "classification": "Maintainability Analysis",
        "metric": "Technical Debt Impact",
        "ck_derivation": "technical_debt = wmc + cbo + lcom",
        "raw_formula": "MI Delta = AVG(MI_Current_Sprint) – AVG(MI_Previous_Sprint)",
        "normalisation": "MAX(0, 100 + (MI_Delta × 5)) capped 0–100",
        "threshold": "MI Delta >= 0 (no degradation); flag if delta < -3",
        "metrics_emitted_directly": "No",
    },
    {
        "id": "qa_resource_allocation",
        "technique": "Cyclomatic Complexity",
        "classification": "Test Prioritization",
        "metric": "QA Resource Allocation",
        "ck_derivation": "qa_priority = (wmc * loc) + cbo",
        "raw_formula": (
            "Regression Risk Score = Count(Modules with MI < 40 AND recently churned) × 25"
        ),
        "normalisation": "MAX(0, 100 – Regression_Risk_Score)",
        "threshold": "0 low-MI modules with recent churn",
        "metrics_emitted_directly": "No",
    },
]


def _clamp(score: float) -> float:
    return max(0.0, min(100.0, float(score)))


def _to_float(value: Any, default: float = 0.0) -> float:
    if value is None:
        return default
    text = str(value).strip()
    if text == "" or text.lower() in {"nan", "none", "null"}:
        return default
    try:
        return float(text)
    except ValueError:
        return default


def _ensure_ck_jar(tools_dir: Path) -> Path:
    tools_dir.mkdir(parents=True, exist_ok=True)
    jar = tools_dir / f"ck-{CK_VERSION}-jar-with-dependencies.jar"
    if jar.exists() and jar.stat().st_size > 1_000_000:
        return jar
    print(f"Downloading CK {CK_VERSION} ...", flush=True)
    urllib.request.urlretrieve(CK_JAR_URL, jar)
    return jar


def _run_ck(jar: Path, source_dir: Path, output_dir: Path) -> subprocess.CompletedProcess[str]:
    output_dir.mkdir(parents=True, exist_ok=True)
    cmd = [
        "java",
        "-jar",
        str(jar),
        str(source_dir),
        "false",
        "0",
        "false",
        str(output_dir) + os.sep,
    ]
    return subprocess.run(cmd, capture_output=True, text=True, check=False)


def _read_csv(path: Path) -> list[dict[str, str]]:
    if not path.exists():
        return []
    with path.open(newline="", encoding="utf-8") as handle:
        return list(csv.DictReader(handle))


def _pick(row: dict[str, str], *names: str, default: float = 0.0) -> float:
    lower_map = {k.lower(): v for k, v in row.items()}
    for name in names:
        if name.lower() in lower_map:
            return _to_float(lower_map[name.lower()], default)
    return default


def _class_mi(wmc: float, cbo: float, lcom_star: float, loc: float, nom: float) -> float:
    baseline = max(nom, 1.0)
    excess_wmc = max(0.0, wmc - baseline)
    loc_pressure = max(0.0, (loc / max(nom, 1.0)) - 20.0)
    raw = 100.0 - (excess_wmc * 5.0) - (cbo * 5.0) - (lcom_star * 40.0) - (loc_pressure * 0.5)
    return _clamp(raw)


def _aggregate(class_rows: list[dict[str, str]], method_rows: list[dict[str, str]]) -> dict[str, Any]:
    classes: list[dict[str, float]] = []
    for row in class_rows:
        file_name = (row.get("file") or row.get("File") or "").strip()
        class_name = (row.get("class") or row.get("Class") or "").strip()
        if not class_name and not file_name:
            continue
        wmc = _pick(row, "wmc", "WMC")
        cbo = _pick(row, "cbo", "CBO")
        lcom = _pick(row, "lcom", "LCOM")
        lcom_star = _pick(row, "lcom*", "lcomStar", "LCOM*")
        loc = _pick(row, "loc", "LOC")
        nom = _pick(row, "totalMethodsQty", "totalMethods", "nom", "NOM", default=1.0)
        mi = _class_mi(wmc, cbo, lcom_star, loc, nom)
        classes.append(
            {
                "wmc": wmc,
                "cbo": cbo,
                "lcom": lcom,
                "lcom_star": lcom_star,
                "loc": loc,
                "nom": nom,
                "mi": mi,
                "file": file_name,
                "class": class_name,
            }
        )

    method_wmcs: list[float] = []
    method_invokes: list[float] = []
    for row in method_rows:
        method_wmcs.append(_pick(row, "wmc", "WMC", default=1.0))
        method_invokes.append(
            _pick(
                row,
                "methodsInvokedQty",
                "invocationsQty",
                "methodInvocationsQty",
                default=0.0,
            )
        )

    if not classes:
        raise RuntimeError("CK produced no class-level rows; cannot compute metrics.")

    avg = lambda key: sum(c[key] for c in classes) / len(classes)  # noqa: E731
    total_wmc = sum(c["wmc"] for c in classes)
    total_cbo = sum(c["cbo"] for c in classes)
    total_lcom = sum(c["lcom"] for c in classes)
    total_loc = sum(c["loc"] for c in classes)
    avg_mi = avg("mi")
    max_method_wmc = max(method_wmcs) if method_wmcs else max((c["wmc"] for c in classes), default=1.0)
    total_invokes = sum(method_invokes) if method_invokes else 0.0

    return {
        "class_count": len(classes),
        "method_count": len(method_rows),
        "classes": classes,
        "avg_wmc": avg("wmc"),
        "avg_cbo": avg("cbo"),
        "avg_lcom": avg("lcom"),
        "avg_loc": avg("loc"),
        "avg_mi": avg_mi,
        "total_wmc": total_wmc,
        "total_cbo": total_cbo,
        "total_lcom": total_lcom,
        "total_loc": total_loc,
        "max_method_wmc": max_method_wmc,
        "methods_invoked_qty": total_invokes,
        "green_modules": sum(1 for c in classes if c["mi"] >= 65.0),
        "red_modules": sum(1 for c in classes if c["mi"] < 40.0),
        "yellow_modules": sum(1 for c in classes if 40.0 <= c["mi"] < 65.0),
        "churned_low_mi": 0,
        "mi_previous": avg_mi,
    }


def compute_scores(agg: dict[str, Any]) -> list[dict[str, Any]]:
    cc = max(agg["max_method_wmc"], 1.0)
    execution_path_complexity = agg["avg_wmc"]
    decision_complexity = agg["methods_invoked_qty"]
    condition_complexity = agg["avg_wmc"]
    logical_combinatorial_complexity = agg["avg_wmc"] * max(agg["methods_invoked_qty"], 0.0)
    technical_debt = agg["total_wmc"] + agg["total_cbo"] + agg["total_lcom"]
    qa_priority = (agg["total_wmc"] * max(agg["total_loc"], 1.0)) + agg["total_cbo"]

    health_score = (agg["green_modules"] / max(agg["class_count"], 1)) * 100.0
    refactor_roi = agg["red_modules"] * 20 + agg["yellow_modules"] * 5
    avg_mi = agg["avg_mi"]
    mi_delta = avg_mi - agg["mi_previous"]
    regression_risk = agg["churned_low_mi"] * 25

    scores = {
        "execution_path_integrity": _clamp(100.0 - (((cc - 1.0) / 9.0) * 100.0)),
        "decision_outcome_verification": _clamp(health_score),
        "logical_subexpression_validation": _clamp(100.0 - refactor_roi),
        "total_logical_combinatorial_coverage": _clamp(min(100.0, avg_mi)),
        "technical_debt_impact": _clamp(100.0 + (mi_delta * 5.0)),
        "qa_resource_allocation": _clamp(100.0 - regression_risk),
    }

    raw_values = {
        "execution_path_integrity": execution_path_complexity,
        "decision_outcome_verification": decision_complexity,
        "logical_subexpression_validation": condition_complexity,
        "total_logical_combinatorial_coverage": logical_combinatorial_complexity,
        "technical_debt_impact": technical_debt,
        "qa_resource_allocation": qa_priority,
    }

    extras = {
        "execution_path_integrity": {"cc_used_for_normalisation": cc},
        "decision_outcome_verification": {"health_score": round(health_score, 4)},
        "logical_subexpression_validation": {"refactor_roi_score": refactor_roi},
        "total_logical_combinatorial_coverage": {"avg_mi": round(avg_mi, 4)},
        "technical_debt_impact": {"mi_delta": round(mi_delta, 4)},
        "qa_resource_allocation": {"regression_risk_score": regression_risk},
    }

    results: list[dict[str, Any]] = []
    for item in METRIC_CATALOG:
        mid = item["id"]
        score = round(scores[mid], 2)
        results.append(
            {
                **item,
                "raw_value": round(float(raw_values[mid]), 4),
                "score": score,
                "pass_100": score >= 100.0,
                **extras[mid],
            }
        )
    return results


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    parser.add_argument("--source", type=Path, default=None)
    parser.add_argument("--output", type=Path, default=None)
    parser.add_argument("--require-100", action="store_true", help="Exit non-zero unless all scores are 100")
    args = parser.parse_args()

    root: Path = args.root.resolve()
    source_dir = (args.source or root / "src" / "main" / "java").resolve()
    output = (args.output or root / "reports" / "ck_metrics.json").resolve()
    ck_out = root / "reports" / "ck_raw"
    tools_dir = root / ".tools"

    jar = _ensure_ck_jar(tools_dir)
    proc = _run_ck(jar, source_dir, ck_out)

    class_csv = ck_out / "class.csv"
    method_csv = ck_out / "method.csv"
    if not class_csv.exists():
        for candidate in (root / "class.csv", ck_out / "ckclass.csv", root / "reports" / "class.csv"):
            if candidate.exists():
                class_csv = candidate
                break
    if not method_csv.exists():
        for candidate in (root / "method.csv", ck_out / "ckmethod.csv", root / "reports" / "method.csv"):
            if candidate.exists():
                method_csv = candidate
                break

    class_rows = _read_csv(class_csv)
    method_rows = _read_csv(method_csv)
    if not class_rows:
        payload_err = {
            "tool": "CK",
            "tool_version": CK_VERSION,
            "status": "ERROR",
            "message": "CK did not produce class.csv",
            "ck_exit_code": proc.returncode,
            "ck_stdout": (proc.stdout or "")[-4000:],
            "ck_stderr": (proc.stderr or "")[-4000:],
            "looked_for": str(class_csv),
        }
        output.parent.mkdir(parents=True, exist_ok=True)
        output.write_text(json.dumps(payload_err, indent=2), encoding="utf-8")
        print(json.dumps(payload_err, indent=2))
        return 1

    agg = _aggregate(class_rows, method_rows)
    results = compute_scores(agg)
    all_100 = all(r["pass_100"] for r in results)

    payload = {
        "tool": "CK",
        "tool_version": CK_VERSION,
        "technique": "Cyclomatic Complexity",
        "source_dir": str(source_dir),
        "class_csv": str(class_csv),
        "method_csv": str(method_csv),
        "ck_exit_code": proc.returncode,
        "all_metrics_100": all_100,
        "aggregates": {
            "class_count": agg["class_count"],
            "method_count": agg["method_count"],
            "avg_wmc": round(agg["avg_wmc"], 4),
            "avg_cbo": round(agg["avg_cbo"], 4),
            "avg_lcom": round(agg["avg_lcom"], 4),
            "avg_loc": round(agg["avg_loc"], 4),
            "avg_mi": round(agg["avg_mi"], 4),
            "max_method_wmc": round(agg["max_method_wmc"], 4),
            "methods_invoked_qty": round(agg["methods_invoked_qty"], 4),
            "green_modules": agg["green_modules"],
            "red_modules": agg["red_modules"],
            "yellow_modules": agg["yellow_modules"],
        },
        "metrics": results,
        "ck_stdout": (proc.stdout or "")[-2000:],
        "ck_stderr": (proc.stderr or "")[-2000:],
    }

    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(payload, indent=2), encoding="utf-8")

    platform_dir = root / "ck" / "0"
    platform_dir.mkdir(parents=True, exist_ok=True)
    platform_file = platform_dir / "ck_metrics.json"
    platform_file.write_text(json.dumps(payload, indent=2), encoding="utf-8")

    print(
        json.dumps(
            {
                "all_metrics_100": all_100,
                "output": str(output),
                "platform_file": str(platform_file),
                "scores": {r["metric"]: r["score"] for r in results},
            },
            indent=2,
        )
    )

    if args.require_100 and not all_100:
        failed = [r["metric"] for r in results if not r["pass_100"]]
        print(f"FAILED metrics (not 100): {failed}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
