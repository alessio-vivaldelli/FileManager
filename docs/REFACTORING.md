# FileManager — Refactoring Report

## Objective

Improve code maintainability, readability, testability and architectural quality while preserving existing functionality.

Each refactoring is validated through regression testing and, where applicable, code quality measurements.

Reference: [Code Quality Baseline](metrics/baseline/BASELINE.md).

## 1. DRY — Don't Repeat Yourself

### FileSystemUtil

- **Problem:** Duplicated copying logic in `copyItems()` and `moveItems()`.
- **Technique:** Extract Method.
- **Solution:** Introduced a shared private method, `copyItem()`.
- **Validation:** Four JUnit regression tests.
- **Result:** Reduced duplication and centralized copying logic and exception handling.
- **Reference:** [PR #1](https://github.com/hash-gdel/FileManager/pull/1).

### DatabasesUtil

- **Problem:** Duplicated map update logic in `loadTagsData()` and `newFileTag()`.
- **Technique:** Extract Method and Simplify Conditional.
- **Solution:** Introduced `addTagAssociation()` using `computeIfAbsent()`.
- **Validation:** Regression integration test covering file-tag associations and SQLite persistence.

| Metric | Before | After |
|---|---:|---:|
| LOC | 338 | 303 |
| WMC | 63 | 60 |
| CBO | 2 | 2 |
| LCOM | 311 | 341 |
| LCOM* | 0.8381 | 0.8433 |
| RFC | 75 | 76 |

**Result:** Reduced LOC by 10.36% and WMC by 4.76%. Cohesion remains a concern requiring further structural refactoring.
## 2. KISS 

### Naming Conventions and Magic Numbers

- **Affected classes:** `DatabasesUtil`, `SearchText`.
- **Problem:** Unclear variable names, inconsistent naming conventions and hardcoded numeric values.
- **Techniques:** Rename Variable and Replace Magic Number with Symbolic Constant.
- **Solution:** Introduced descriptive variable names, consistent camelCase naming and named constants for color generation and search timeout.
- **Validation:** Regression tests covering color generation and automatic search text clearing.
- **Result:** Improved code readability and understandability without modifying existing functionality.

## Conclusion

The final quality assessment will compare the refactored implementation with the recorded baseline.