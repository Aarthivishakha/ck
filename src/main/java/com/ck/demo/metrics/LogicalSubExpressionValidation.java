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
}
