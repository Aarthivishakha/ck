package com.ck.demo.metrics;

/**
 * Classification: Logic Coverage Metric
 * Metric: Total Logical Combinatorial Coverage
 *
 * CK signal: high method WMC from many independent boolean factors.
 * Full combinatorial coverage = 2^n input combinations for n independent flags.
 */
public final class LogicalCombinatorialCoverage {

    private LogicalCombinatorialCoverage() {
    }

    /**
     * Four independent flags → 16 logical combinations.
     * CK WMC reflects decision density; tests should cover the full truth table.
     */
    public static int scoreFlags(boolean w, boolean x, boolean y, boolean z) {
        int score = 0;
        if (w) {
            score += 1;
        }
        if (x) {
            score += 2;
        }
        if (y) {
            score += 4;
        }
        if (z) {
            score += 8;
        }

        if (w && x && y && z) {
            return score + 16;
        }
        if ((w || x) && (y || z)) {
            return score + 4;
        }
        if (w ^ x) {
            return score + 2;
        }
        return score;
    }

    /**
     * Three ordinal decisions × two boolean flags → combinatorial explosion of paths.
     */
    public static String route(char channel, int priority, boolean vip, boolean retry) {
        if (channel == 'E') {
            if (priority > 5) {
                return vip ? "EMAIL_VIP" : "EMAIL_HIGH";
            }
            return retry ? "EMAIL_RETRY" : "EMAIL_NORMAL";
        } else if (channel == 'S') {
            if (priority > 5) {
                return vip ? "SMS_VIP" : "SMS_HIGH";
            }
            return retry ? "SMS_RETRY" : "SMS_NORMAL";
        } else if (channel == 'P') {
            if (priority > 5) {
                return vip ? "PUSH_VIP" : "PUSH_HIGH";
            }
            return retry ? "PUSH_RETRY" : "PUSH_NORMAL";
        }
        return "UNKNOWN";
    }
}
