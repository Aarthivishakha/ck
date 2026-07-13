# CK Cyclomatic Complexity Metrics Demo

Single-branch **100% Java** repository designed so that [Maurício Aniche's CK](https://github.com/mauricioaniche/ck) static analysis tool can surface **all six Cyclomatic Complexity classifications** via **WMC** (Weighted Methods per Class / McCabe complexity) and related method-level branch counts.

| Technique | Classification | Metric | CK signal | Demo class |
|-----------|----------------|--------|-----------|------------|
| Cyclomatic Complexity | Static Analysis Metric | Execution Path Integrity | Method/class `WMC`, loops, comparisons | `ExecutionPathIntegrity` |
| Cyclomatic Complexity | Decision Coverage | Decision Outcome Verification | Binary decisions counted in `WMC` | `DecisionOutcomeVerification` |
| Cyclomatic Complexity | Condition Coverage | Logical Sub-expression Validation | Compound `&&` / `\|\|` / `!` branches in `WMC` | `LogicalSubExpressionValidation` |
| Cyclomatic Complexity | Logic Coverage Metric | Total Logical Combinatorial Coverage | High decision density across flag matrices | `LogicalCombinatorialCoverage` |
| Cyclomatic Complexity | Maintainability Analysis | Technical Debt Impact | High class `WMC`, `maxNestedBlocks` | `TechnicalDebtImpact` |
| Cyclomatic Complexity | Test Prioritization | QA Resource Allocation | Rank `method.csv` by `WMC` descending | `QaResourceAllocation` |

**Rule satisfied:** this repository has **exactly one branch** (`main`).

## Project layout (Java only)

```
pom.xml
src/main/java/com/ck/demo/metrics/   # one Java class per metric row
src/test/java/com/ck/demo/metrics/   # JUnit decision / condition / combinatorial tests
METRICS_MAP.csv                      # metric → class mapping reference
```

No Python, shell, or batch scripts are committed. CK is invoked as an external Java JAR through Maven.

## Prerequisites

- Java 17+
- Maven 3.9+

## Run unit tests

```bash
mvn test
```

## Run CK analysis (downloads CK JAR via Maven)

```bash
mvn -Pck-only validate verify
```

CSV output is written to:

- `target/ck-output/class.csv`
- `target/ck-output/method.csv`

## Clone

```bash
git clone https://github.com/Aarthivishakha/ck.git
cd ck
git checkout main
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
