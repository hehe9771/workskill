package vip.ql.finance.modular.currency.support;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SubsidyGoldSupportTest {

    @Test
    void legacySignInSceneStaysSix() {
        assertEquals(6, SubsidyGoldSupport.LEGACY_SCENE);
    }

    @Test
    void movableAmountIsTheSmallerOfBalanceAndSceneNet() {
        assertEquals(new BigDecimal("3.00"), SubsidyGoldSupport.movable(new BigDecimal("3.00"), new BigDecimal("8.00")));
        assertEquals(new BigDecimal("2.50"), SubsidyGoldSupport.movable(new BigDecimal("9.00"), new BigDecimal("2.50")));
        assertEquals(BigDecimal.ZERO, SubsidyGoldSupport.movable(new BigDecimal("-1"), new BigDecimal("4")));
        assertEquals(BigDecimal.ZERO, SubsidyGoldSupport.movable(new BigDecimal("4"), new BigDecimal("-2")));
        assertEquals(BigDecimal.ZERO, SubsidyGoldSupport.movable(null, null));
    }

    @Test
    void withdrawKeepsSubsidyUntilOtherCommissionIsUsedUp() {
        assertEquals(new BigDecimal("8.00"),
                SubsidyGoldSupport.subsidyAfterBalanceDebit(new BigDecimal("18.00"), new BigDecimal("8.00")));
        assertEquals(new BigDecimal("3.00"),
                SubsidyGoldSupport.subsidyAfterBalanceDebit(new BigDecimal("3.00"), new BigDecimal("8.00")));
    }
}
