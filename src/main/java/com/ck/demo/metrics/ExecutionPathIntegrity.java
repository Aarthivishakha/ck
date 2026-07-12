package com.ck.demo.metrics;

/**
 * Classification: Static Analysis Metric
 * Metric: Execution Path Integrity
 *
 * CK signal: method-level WMC (branch count) and class-level WMC.
 * Multiple independent control-flow branches form distinct execution paths
 * that static analysis must enumerate for path integrity.
 */
public final class ExecutionPathIntegrity {

    private ExecutionPathIntegrity() {
    }

    /**
     * Cyclomatic complexity ~ 5 (entry + if + else-if + else-if + switch arms).
     * Each branch is a distinct execution path CK counts via WMC.
     */
    public static String classifyRisk(int score, char band) {
        if (score < 0) {
            return "INVALID";
        } else if (score < 40) {
            return "LOW";
        } else if (score < 70) {
            return "MEDIUM";
        }

        switch (band) {
            case 'A':
                return "HIGH_A";
            case 'B':
                return "HIGH_B";
            default:
                return "HIGH_DEFAULT";
        }
    }

    /**
     * Nested loops + early exit → additional path edges for integrity checks.
     */
    public static int scanMatrix(int[][] grid, int threshold) {
        if (grid == null || grid.length == 0) {
            return -1;
        }

        int hits = 0;
        for (int[] row : grid) {
            if (row == null) {
                continue;
            }
            for (int value : row) {
                if (value >= threshold) {
                    hits++;
                    if (hits > 100) {
                        return hits;
                    }
                }
            }
        }
        return hits;
    }
}
