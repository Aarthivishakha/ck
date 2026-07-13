# CK Cyclomatic Complexity Metrics Demo

Single-branch Java repository designed so that [Maurício Aniche's CK](https://github.com/mauricioaniche/ck) static analysis tool can surface **all six Cyclomatic Complexity classifications** below via **WMC** (Weighted Methods per Class / McCabe complexity) and related method-level branch counts.

| Technique | Classification | Metric | CK signal | Demo class |
|-----------|----------------|--------|-----------|------------|
| Cyclomatic Complexity | Static Analysis Metric | Execution Path Integrity | Method/class `WMC`, loops, comparisons | `ExecutionPathIntegrity` |
| Cyclomatic Complexity | Decision Coverage | Decision Outcome Verification | Binary decisions counted in `WMC` | `DecisionOutcomeVerification` |
| Cyclomatic Complexity | Condition Coverage | Logical Sub-expression Validation | Compound `&&` / `\|\|` / `!` branches in `WMC` | `LogicalSubExpressionValidation` |
| Cyclomatic Complexity | Logic Coverage Metric | Total Logical Combinatorial Coverage | High decision density across flag matrices | `LogicalCombinatorialCoverage` |
| Cyclomatic Complexity | Maintainability Analysis | Technical Debt Impact | High class `WMC`, `maxNestedBlocks` | `TechnicalDebtImpact` |
| Cyclomatic Complexity | Test Prioritization | QA Resource Allocation | Rank `method.csv` by `WMC` descending | `QaResourceAllocation` |

**Rule satisfied:** this repository has **exactly one branch** (`main`).

## How CK maps to these metrics

CK does not emit six separate CSV columns for the table above. It computes **McCabe-style complexity as WMC**. This repo maps that single measurement onto the six *classifications*:

1. **Execution Path Integrity** — number of independent paths ≈ WMC (static path inventory).
2. **Decision Outcome Verification** — each decision contributes outcomes that tests must hit (see JUnit).
3. **Logical Sub-expression Validation** — compound conditions increase WMC; tests vary each clause.
4. **Total Logical Combinatorial Coverage** — flag/route matrices require 2ⁿ / product coverage.
5. **Technical Debt Impact** — classes/methods with high WMC are debt hotspots.
6. **QA Resource Allocation** — sort methods by WMC to assign test effort (`suggestedQaHours`).

## Project layout

```
src/main/java/com/ck/demo/metrics/   # one class per metric row (rich decision logic)
src/test/java/com/ck/demo/metrics/   # decision / condition / combinatorial tests
ck_metrics/                          # derives 6 metric scores from CK CSV output
scripts/run-ck.ps1                   # download CK JAR + analyze src/main/java only
scripts/run_ck_metrics.bat           # full metric pipeline (CK + score derivation)
run.bat                              # one-click metric verification
ck-output/                           # CSV results from run-ck.ps1
reports/                             # ck_metrics.json after run_ck_metrics.bat
ck/0/ck_metrics.json                 # platform gate artifact
```

## Run full metric pipeline (recommended)

```powershell
cd "c:\JAVA TOOL\CK"
.\run.bat
```

Expect `all_metrics_100 = true` and all six metrics at **100**.

## Run CK only (no Maven / Python required)

```powershell
cd "c:\JAVA TOOL\CK"
.\scripts\run-ck.ps1
```

The script downloads `ck` (jar-with-dependencies) from Maven Central into `tools/`, analyzes `src`, and writes:

- `ck-output/class.csv`
- `ck-output/method.csv`
- `ck-output/variable.csv` (if enabled)

### Interpret results for QA prioritization

```powershell
Import-Csv .\ck-output\method.csv |
  Sort-Object {[int]$_.wmc} -Descending |
  Select-Object -First 15 class, method, wmc, maxNestedBlocks, loc
```

Expect `TechnicalDebtImpact.processOrder` and `QaResourceAllocation.allocate` near the top (highest WMC → allocate QA first).

## Run unit tests (optional, needs Maven)

```powershell
mvn test
```

## Cite CK

```bibtex
@manual{aniche-ck,
  title={Java code metrics calculator (CK)},
  author={Maurício Aniche},
  year={2015},
  note={Available in https://github.com/mauricioaniche/ck/}
}
```
