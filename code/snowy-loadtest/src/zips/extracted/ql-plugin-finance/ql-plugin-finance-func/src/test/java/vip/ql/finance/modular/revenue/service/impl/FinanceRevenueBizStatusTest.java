package vip.ql.finance.modular.revenue.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceRevenueBizStatusTest {

    @Test
    void pendingBizEarningMatchesPendingFilterOnly() {
        assertTrue(FinanceRevenueServiceImpl.bizStatusMatches("PENDING", "pending"));
        assertTrue(FinanceRevenueServiceImpl.bizStatusMatches(null, "pending"));
        assertFalse(FinanceRevenueServiceImpl.bizStatusMatches("SETTLED", "pending"));
        assertEquals("SETTLED", FinanceRevenueServiceImpl.toAllocSettleStatus("received"));
        assertEquals("SETTLED", FinanceRevenueServiceImpl.toAllocSettleStatus("settled"));
        assertEquals("PENDING", FinanceRevenueServiceImpl.toAllocSettleStatus("pending"));
    }
}
