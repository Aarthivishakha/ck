package com.ck.demo.metrics;

/**
 * Classification: Maintainability Analysis
 * Metric: Technical Debt Impact
 *
 * CK signal: elevated class/method WMC and max nested blocks correlate with
 * technical debt — harder to change, higher defect risk, higher maintenance cost.
 *
 * Intentionally dense control flow to surface debt in CK CSV output.
 */
public final class TechnicalDebtImpact {

    private TechnicalDebtImpact() {
    }

    /**
     * High cyclomatic complexity method — primary debt hotspot for CK WMC.
     * Prefer refactoring into smaller methods; kept dense for metric demonstration.
     */
    public static String processOrder(String type, int qty, double price,
                                      boolean member, boolean express,
                                      boolean international, int stock) {
        if (type == null || type.isEmpty()) {
            return "REJECT_TYPE";
        }
        if (qty <= 0 || price < 0) {
            return "REJECT_INPUT";
        }
        if (stock < qty) {
            if (express) {
                return "BACKORDER_EXPRESS";
            }
            return "BACKORDER";
        }

        double total = qty * price;
        if (member) {
            if (total > 500) {
                total *= 0.85;
            } else if (total > 200) {
                total *= 0.90;
            } else {
                total *= 0.95;
            }
        }

        if (international) {
            if (total > 1000) {
                if (express) {
                    return "INTL_EXPRESS_DUTY:" + total;
                }
                return "INTL_DUTY:" + total;
            }
            if (express) {
                return "INTL_EXPRESS:" + total;
            }
            return "INTL:" + total;
        }

        switch (type) {
            case "PHYSICAL":
                if (express) {
                    return qty > 10 ? "PHYS_EXPRESS_BULK:" + total : "PHYS_EXPRESS:" + total;
                }
                return qty > 10 ? "PHYS_BULK:" + total : "PHYS:" + total;
            case "DIGITAL":
                return member ? "DIGITAL_MEMBER:" + total : "DIGITAL:" + total;
            case "SERVICE":
                if (member && express) {
                    return "SERVICE_PRIORITY:" + total;
                }
                return "SERVICE:" + total;
            default:
                return "UNKNOWN_TYPE:" + total;
        }
    }

    /** Secondary debt indicator: deep nesting increases maxNestedBlocks in CK. */
    public static int nestedRisk(int a, int b, int c) {
        int risk = 0;
        if (a > 0) {
            if (b > 0) {
                if (c > 0) {
                    if (a + b + c > 10) {
                        if (a > b) {
                            risk = 5;
                        } else {
                            risk = 4;
                        }
                    } else {
                        risk = 3;
                    }
                } else {
                    risk = 2;
                }
            } else {
                risk = 1;
            }
        }
        return risk;
    }
}
