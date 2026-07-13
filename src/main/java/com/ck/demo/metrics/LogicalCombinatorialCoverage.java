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
     * Five independent flags → 32 logical combinations for deeper combinatorial coverage.
     */
    public static int scoreFiveFlags(boolean a, boolean b, boolean c, boolean d, boolean e) {
        int mask = 0;
        if (a) {
            mask |= 1;
        }
        if (b) {
            mask |= 2;
        }
        if (c) {
            mask |= 4;
        }
        if (d) {
            mask |= 8;
        }
        if (e) {
            mask |= 16;
        }

        if (a && b && c && d && e) {
            return mask + 32;
        }
        if ((a || b) && (c || d) && e) {
            return mask + 16;
        }
        if ((a ^ b) && (c ^ d)) {
            return mask + 8;
        }
        if (a && !b && c) {
            return mask + 4;
        }
        return mask;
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

    /**
     * Expanded dispatch matrix: channel × priority band × vip × retry × express.
     */
    public static String dispatchOrder(char channel, int priority, boolean vip,
                                       boolean retry, boolean express) {
        if (channel == 'W') {
            if (express && vip) {
                return priority > 7 ? "WEB_EXPRESS_VIP_URGENT" : "WEB_EXPRESS_VIP";
            }
            if (express) {
                return retry ? "WEB_EXPRESS_RETRY" : "WEB_EXPRESS";
            }
            return vip ? "WEB_VIP" : "WEB_STANDARD";
        }
        if (channel == 'A') {
            if (priority > 8) {
                return express ? "API_CRITICAL_EXPRESS" : "API_CRITICAL";
            }
            if (priority > 4) {
                return retry ? "API_RETRY" : "API_NORMAL";
            }
            return vip ? "API_VIP" : "API_LOW";
        }
        if (channel == 'B') {
            if (vip && retry) {
                return "BATCH_VIP_RETRY";
            }
            if (express) {
                return priority > 6 ? "BATCH_EXPRESS_HIGH" : "BATCH_EXPRESS";
            }
            return "BATCH_STANDARD";
        }
        return "UNKNOWN_CHANNEL";
    }

    /**
     * Bitmask evaluator — 4-bit input yields 16 distinct logical states.
     */
    public static String evaluateBitmask(int bits) {
        boolean b0 = (bits & 1) != 0;
        boolean b1 = (bits & 2) != 0;
        boolean b2 = (bits & 4) != 0;
        boolean b3 = (bits & 8) != 0;

        if (b0 && b1 && b2 && b3) {
            return "ALL_ON";
        }
        if (!b0 && !b1 && !b2 && !b3) {
            return "ALL_OFF";
        }
        if ((b0 || b1) && (b2 || b3)) {
            return "SPLIT_HALF";
        }
        if (b0 ^ b1 ^ b2 ^ b3) {
            return "ODD_PARITY";
        }
        return "PARTIAL:" + bits;
    }
}
