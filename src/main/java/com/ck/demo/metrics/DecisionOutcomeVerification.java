package com.ck.demo.metrics;

/**
 * Classification: Decision Coverage
 * Metric: Decision Outcome Verification
 *
 * CK signal: WMC from binary decisions (if / while predicates).
 * Each decision has two outcomes (true/false); tests must verify both.
 */
public final class DecisionOutcomeVerification {

    private DecisionOutcomeVerification() {
    }

    /** One decision → two outcomes: eligible / not eligible. */
    public static boolean isEligible(int age, boolean active) {
        if (age >= 18 && active) {
            return true;
        }
        return false;
    }

    /** Guard decision + loop decision outcomes. */
    public static int countUntilLimit(int[] values, int limit) {
        if (values == null) {
            return 0;
        }

        int total = 0;
        int i = 0;
        while (i < values.length) {
            if (values[i] > 0) {
                total += values[i];
            }
            if (total >= limit) {
                break;
            }
            i++;
        }
        return total;
    }

    /** Ternary decision outcomes for discount tiers. */
    public static double applyDiscount(double price, boolean premium, boolean holiday) {
        if (price <= 0) {
            return 0.0;
        }
        double rate = premium ? 0.20 : (holiday ? 0.10 : 0.0);
        return price * (1.0 - rate);
    }
}
