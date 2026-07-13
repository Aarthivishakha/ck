# Testable Metrics: CK — Cyclomatic Complexity

Source: `Testable_Strategy_Metrics_Mapping_v0.2` → White Box → Java primary tool **CK**.

## Tool context

| Field | Value |
|-------|-------|
| L1 Strategy | White Box |
| L2 Testing Type | Structural Analysis |
| L3 Technique | Cyclomatic Complexity |
| Tool | CK |
| Secondary (Java) | Pmd |

## Metric catalogue

### 1. Static Analysis Metric → Execution Path Integrity

- **CK derivation:** `execution_path_complexity = wmc`
- **Raw:** `CC = E – N + 2P`
- **Threshold:** ≤ 10 per function (lower is better)
- **Score:** `MAX(0, 100 – ((CC–1)/9 × 100))`

### 2. Decision Coverage → Decision Outcome Verification

- **CK derivation:** `decision_complexity = methodsInvokedQty`
- **Raw:** `Health Score = (Modules with MI >= 65 / Total Modules) × 100`
- **Threshold:** ≥ 80% of modules in green zone (MI ≥ 65)
- **Score:** Health Score % (gate at 80%)

### 3. Condition Coverage → Logical Sub-expression Validation

- **CK derivation:** `condition_complexity = wmc`
- **Raw:** `Refactor ROI Score = Count(MI < 40)×20 + Count(MI 40–64)×5`
- **Threshold:** 0 modules in red zone; &lt; 10 in yellow zone
- **Score:** `MAX(0, 100 – Refactor_ROI_Score)`

### 4. Logic Coverage Metric → Total Logical Combinatorial Coverage

- **CK derivation:** `logical_combinatorial_complexity = wmc * methodsInvokedQty`
- **Raw:** `Testability Score = AVG(MI)`
- **Threshold:** AVG MI ≥ 65
- **Score:** `MIN(100, AVG_MI)`

### 5. Maintainability Analysis → Technical Debt Impact

- **CK derivation:** `technical_debt = wmc + cbo + lcom`
- **Raw:** `MI Delta = AVG(MI_Current) – AVG(MI_Previous)`
- **Threshold:** MI Delta ≥ 0
- **Score:** `MAX(0, 100 + (MI_Delta × 5))`

### 6. Test Prioritization → QA Resource Allocation

- **CK derivation:** `qa_priority = (wmc * loc) + cbo`
- **Raw:** `Regression Risk Score = Count(MI < 40 AND recently churned) × 25`
- **Threshold:** 0 low-MI modules with recent churn
- **Score:** `MAX(0, 100 – Regression_Risk_Score)`

## Verification command

```bash
python ck_metrics/compute_cyclomatic_metrics.py --require-100
```

Expected: `all_metrics_100 = true` and every metric `score = 100`.

## Repository policy

This repository is single-branch only: `main`.
