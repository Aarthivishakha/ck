package com.ck.demo.metrics;

/**
 * Classification: Decision Coverage
 * Metric: Decision Outcome Verification
 *
 * CK signal: WMC from binary decisions (if / while / switch / ternary predicates).
 * Each decision has true/false outcomes that tests must verify independently.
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

    /**
     * Multi-branch credit decision tree — each predicate is a binary outcome pair.
     * CK counts every if / else-if / switch arm as separate decision edges.
     */
    public static String classifyCreditRisk(int score, int delinquencies, boolean secured, char tier) {
        if (score < 300) {
            return "REJECT_LOW_SCORE";
        }
        if (delinquencies > 3) {
            return secured ? "REVIEW_SECURED_DELINQUENT" : "REJECT_DELINQUENT";
        }
        if (score < 580) {
            return "SUBPRIME";
        }
        if (score < 700) {
            switch (tier) {
                case 'A':
                    return "NEAR_PRIME_A";
                case 'B':
                    return "NEAR_PRIME_B";
                default:
                    return "NEAR_PRIME_DEFAULT";
            }
        }
        if (secured && delinquencies == 0) {
            return "PRIME_SECURED";
        }
        return score >= 780 ? "SUPER_PRIME" : "PRIME";
    }

    /**
     * Retry loop with multiple exit decisions: success, exhausted, invalid input.
     */
    public static int retryOperation(int maxAttempts, boolean[] outcomes) {
        if (maxAttempts <= 0 || outcomes == null || outcomes.length == 0) {
            return -1;
        }

        int attempts = 0;
        do {
            if (outcomes[attempts % outcomes.length]) {
                return attempts + 1;
            }
            attempts++;
        } while (attempts < maxAttempts);

        return 0;
    }

    /**
     * Transaction routing with nested binary guards and switch fall-through paths.
     */
    public static String routeTransaction(String channel, double amount, boolean fraudFlag, boolean vip) {
        if (channel == null || channel.isEmpty()) {
            return "INVALID_CHANNEL";
        }
        if (amount <= 0) {
            return "INVALID_AMOUNT";
        }
        if (fraudFlag) {
            return amount > 10_000 ? "FRAUD_ESCALATION" : "FRAUD_HOLD";
        }

        switch (channel.toUpperCase()) {
            case "CARD":
                if (vip) {
                    return amount > 5_000 ? "CARD_VIP_HIGH" : "CARD_VIP";
                }
                return amount > 1_000 ? "CARD_REVIEW" : "CARD_STANDARD";
            case "ACH":
                return amount > 25_000 ? "ACH_MANUAL" : "ACH_AUTO";
            case "WIRE":
                return vip ? "WIRE_PRIORITY" : "WIRE_STANDARD";
            default:
                return "UNKNOWN_CHANNEL";
        }
    }
}
