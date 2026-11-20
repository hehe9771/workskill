package vip.ql.signin.api.support;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BalanceLegacyDrawCapTest {

    @Test
    void alreadyOverEntitledPaysOneCent() {
        assertAmount("0.01", BalanceLegacyDrawCap.apply(
                new BigDecimal("1.65"), new BigDecimal("100.00"), new BigDecimal("110.00")));
    }

    @Test
    void crossingDrawPaysTheGap() {
        assertAmount("0.30", BalanceLegacyDrawCap.apply(
                new BigDecimal("1.65"), new BigDecimal("100.00"), new BigDecimal("99.70")));
    }

    @Test
    void zeroGapPaysOneCent() {
        assertAmount("0.01", BalanceLegacyDrawCap.apply(
                new BigDecimal("1.65"), new BigDecimal("100.00"), new BigDecimal("100.00")));
    }

    @Test
    void underEntitledKeepsProposedAmount() {
        assertAmount("1.65", BalanceLegacyDrawCap.apply(
                new BigDecimal("1.65"), new BigDecimal("100.00"), new BigDecimal("40.00")));
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                () -> "expected " + expected + " but was " + actual);
    }
}
