package com.ck.demo.metrics;

/**
 * Classification: Test Prioritization
 * Metric: QA Resource Allocation
 *
 * CK signal: rank methods by WMC (descending) to allocate QA effort.
 * Higher complexity → higher test priority / more review time.
 */
public final class QaResourceAllocation {

    private QaResourceAllocation() {
    }

    /** Low complexity — low QA priority. */
    public static int add(int a, int b) {
        return a + b;
    }

    /** Medium complexity — medium QA priority. */
    public static String tier(int points) {
        if (points < 0) {
            return "NONE";
        }
        if (points < 50) {
            return "BRONZE";
        }
        if (points < 100) {
            return "SILVER";
        }
        return "GOLD";
    }

    /**
     * High complexity — allocate QA first.
     * Use CK method.csv sorted by WMC to drive prioritization.
     */
    public static String allocate(String severity, boolean regression,
                                  boolean customerFacing, int failureCount) {
        if (severity == null) {
            return "TRIAGE_NEEDED";
        }

        switch (severity.toUpperCase()) {
            case "CRITICAL":
                if (customerFacing || failureCount > 3) {
                    return "P0_IMMEDIATE";
                }
                return regression ? "P0_REGRESSION" : "P1_CRITICAL";
            case "HIGH":
                if (customerFacing && regression) {
                    return "P1_CUSTOMER_REGRESSION";
                }
                if (failureCount > 5) {
                    return "P1_FLAKY_HOTSPOT";
                }
                return "P2_HIGH";
            case "MEDIUM":
                return failureCount > 0 ? "P2_WATCH" : "P3_MEDIUM";
            case "LOW":
                return customerFacing ? "P3_LOW_VISIBLE" : "P4_BACKLOG";
            default:
                return "UNRANKED";
        }
    }

    /**
     * Helper used by reporting scripts: maps CK WMC to suggested QA hours.
     */
    public static double suggestedQaHours(int wmc) {
        if (wmc <= 1) {
            return 0.25;
        }
        if (wmc <= 5) {
            return 1.0;
        }
        if (wmc <= 10) {
            return 3.0;
        }
        if (wmc <= 20) {
            return 6.0;
        }
        return 10.0;
    }
}
