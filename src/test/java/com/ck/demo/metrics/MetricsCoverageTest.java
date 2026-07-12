package com.ck.demo.metrics;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecutionPathIntegrityTest {

    @Test
    void coversInvalidAndLowMediumPaths() {
        assertEquals("INVALID", ExecutionPathIntegrity.classifyRisk(-1, 'A'));
        assertEquals("LOW", ExecutionPathIntegrity.classifyRisk(10, 'A'));
        assertEquals("MEDIUM", ExecutionPathIntegrity.classifyRisk(50, 'A'));
    }

    @Test
    void coversHighSwitchPaths() {
        assertEquals("HIGH_A", ExecutionPathIntegrity.classifyRisk(80, 'A'));
        assertEquals("HIGH_B", ExecutionPathIntegrity.classifyRisk(80, 'B'));
        assertEquals("HIGH_DEFAULT", ExecutionPathIntegrity.classifyRisk(80, 'Z'));
    }

    @Test
    void coversMatrixScanPaths() {
        assertEquals(-1, ExecutionPathIntegrity.scanMatrix(null, 1));
        assertEquals(2, ExecutionPathIntegrity.scanMatrix(new int[][]{{1, 2}, {0, 3}}, 2));
    }
}

class DecisionOutcomeVerificationTest {

    @Test
    void verifiesBothEligibilityOutcomes() {
        assertTrue(DecisionOutcomeVerification.isEligible(21, true));
        assertFalse(DecisionOutcomeVerification.isEligible(21, false));
        assertFalse(DecisionOutcomeVerification.isEligible(16, true));
    }

    @Test
    void verifiesDiscountDecisionOutcomes() {
        assertEquals(0.0, DecisionOutcomeVerification.applyDiscount(0, true, true));
        assertEquals(80.0, DecisionOutcomeVerification.applyDiscount(100, true, false), 0.001);
        assertEquals(90.0, DecisionOutcomeVerification.applyDiscount(100, false, true), 0.001);
        assertEquals(100.0, DecisionOutcomeVerification.applyDiscount(100, false, false), 0.001);
    }
}

class LogicalSubExpressionValidationTest {

    @ParameterizedTest
    @CsvSource({
            "true, true, false, false, true",
            "true, false, true, false, true",
            "true, false, false, false, false",
            "false, true, true, false, false",
            "true, true, true, true, false"
    })
    void validatesAuthSubExpressions(boolean auth, boolean admin, boolean editor,
                                     boolean locked, boolean expected) {
        assertEquals(expected, LogicalSubExpressionValidation.canEdit(auth, admin, editor, locked));
    }

    @Test
    void validatesGateSubExpressions() {
        assertEquals("OPEN", LogicalSubExpressionValidation.gateStatus(true, false, false));
        assertEquals("HOLD", LogicalSubExpressionValidation.gateStatus(false, true, true));
        assertEquals("CLOSED", LogicalSubExpressionValidation.gateStatus(false, false, true));
    }
}

class LogicalCombinatorialCoverageTest {

    @Test
    void coversAllSixteenFlagCombinations() {
        int distinct = 0;
        for (int mask = 0; mask < 16; mask++) {
            boolean w = (mask & 1) != 0;
            boolean x = (mask & 2) != 0;
            boolean y = (mask & 4) != 0;
            boolean z = (mask & 8) != 0;
            int result = LogicalCombinatorialCoverage.scoreFlags(w, x, y, z);
            assertTrue(result >= 0);
            distinct++;
        }
        assertEquals(16, distinct);
    }

    @Test
    void coversChannelPriorityVipRetryMatrix() {
        assertEquals("EMAIL_VIP", LogicalCombinatorialCoverage.route('E', 9, true, false));
        assertEquals("SMS_RETRY", LogicalCombinatorialCoverage.route('S', 1, false, true));
        assertEquals("PUSH_NORMAL", LogicalCombinatorialCoverage.route('P', 1, false, false));
        assertEquals("UNKNOWN", LogicalCombinatorialCoverage.route('X', 1, false, false));
    }
}

class TechnicalDebtImpactTest {

    @Test
    void exercisesDebtHotspotBranches() {
        assertEquals("REJECT_TYPE", TechnicalDebtImpact.processOrder("", 1, 1, false, false, false, 5));
        assertEquals("BACKORDER", TechnicalDebtImpact.processOrder("PHYSICAL", 5, 10, false, false, false, 1));
        assertTrue(TechnicalDebtImpact.processOrder("PHYSICAL", 2, 100, true, true, true, 10)
                .startsWith("INTL"));
        assertTrue(TechnicalDebtImpact.processOrder("DIGITAL", 1, 50, true, false, false, 10)
                .startsWith("DIGITAL_MEMBER"));
    }

    @Test
    void exercisesNestedRiskDebt() {
        assertEquals(5, TechnicalDebtImpact.nestedRisk(6, 5, 1));
        assertEquals(0, TechnicalDebtImpact.nestedRisk(0, 1, 1));
    }
}

class QaResourceAllocationTest {

    @Test
    void prioritizesBySeverityAndSignals() {
        assertEquals("P0_IMMEDIATE",
                QaResourceAllocation.allocate("CRITICAL", false, true, 1));
        assertEquals("P1_CUSTOMER_REGRESSION",
                QaResourceAllocation.allocate("HIGH", true, true, 0));
        assertEquals("P4_BACKLOG",
                QaResourceAllocation.allocate("LOW", false, false, 0));
    }

    @Test
    void mapsWmcToQaHours() {
        assertEquals(0.25, QaResourceAllocation.suggestedQaHours(1));
        assertEquals(10.0, QaResourceAllocation.suggestedQaHours(25));
    }
}
