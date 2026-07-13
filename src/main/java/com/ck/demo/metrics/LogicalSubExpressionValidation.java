package com.ck.demo.metrics;

/**
 * Classification: Condition Coverage
 * Metric: Logical Sub-expression Validation
 *
 * CK signal: WMC rises with compound boolean expressions (&&, ||, !).
 * Each atomic sub-expression must be evaluated true and false for condition coverage.
 */
public final class LogicalSubExpressionValidation {

    private LogicalSubExpressionValidation() {
    }

    /**
     * Sub-expressions: authenticated, roleAdmin, roleEditor, accountLocked.
     * Short-circuit && / || requires each clause to be validated independently.
     */
    public static boolean canEdit(boolean authenticated, boolean roleAdmin,
                                  boolean roleEditor, boolean accountLocked) {
        if (!authenticated || accountLocked) {
            return false;
        }
        return roleAdmin || roleEditor;
    }

    /**
     * Nested logical sub-expressions over range and flag combinations.
     */
    public static boolean withinPolicy(int value, boolean allowNegative, boolean strict) {
        boolean nonNegative = value >= 0;
        boolean inRange = value <= 100;
        boolean strictOk = !strict || (value % 2 == 0);

        if ((nonNegative || allowNegative) && inRange && strictOk) {
            return true;
        }
        return false;
    }

    /** Negation and mixed operators for sub-expression truth tables. */
    public static String gateStatus(boolean a, boolean b, boolean c) {
        if (a && (b || !c)) {
            return "OPEN";
        }
        if (!a && b && c) {
            return "HOLD";
        }
        return "CLOSED";
    }

    /**
     * Five-clause security policy — each boolean is an independent sub-expression.
     */
    public static boolean evaluateSecurityPolicy(boolean mfaEnabled, boolean trustedDevice,
                                                 boolean ipAllowListed, boolean sessionFresh,
                                                 boolean riskScoreLow) {
        boolean strongAuth = mfaEnabled || trustedDevice;
        boolean networkOk = ipAllowListed || !sessionFresh;
        boolean riskOk = riskScoreLow && (mfaEnabled || ipAllowListed);

        if (strongAuth && networkOk && riskOk) {
            return true;
        }
        if (!mfaEnabled && trustedDevice && ipAllowListed && sessionFresh) {
            return true;
        }
        return false;
    }

    /**
     * Permission resolver with layered negation and mixed && / || chains.
     */
    public static String resolvePermission(boolean owner, boolean delegate, boolean readOnly,
                                           boolean expired, boolean featureEnabled) {
        if (expired) {
            return "DENY_EXPIRED";
        }
        if (!featureEnabled) {
            return owner ? "OWNER_DISABLED_FEATURE" : "DENY_DISABLED_FEATURE";
        }
        if (owner || (delegate && !readOnly)) {
            return "ALLOW_WRITE";
        }
        if (readOnly && (owner || delegate)) {
            return "ALLOW_READ";
        }
        return "DENY";
    }

    /**
     * Filter matcher exercising short-circuit evaluation across four dimensions.
     */
    public static boolean matchFilter(int age, String region, boolean newsletter,
                                      boolean premium, boolean gdprConsent) {
        boolean ageOk = age >= 18 && age <= 120;
        boolean regionOk = region != null && !region.isBlank();
        boolean marketingOk = !newsletter || (premium && gdprConsent);
        boolean complianceOk = gdprConsent || !newsletter;

        return ageOk && regionOk && marketingOk && complianceOk;
    }
}
