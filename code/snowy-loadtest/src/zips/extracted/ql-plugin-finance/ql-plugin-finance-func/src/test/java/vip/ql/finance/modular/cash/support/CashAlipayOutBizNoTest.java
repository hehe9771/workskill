package vip.ql.finance.modular.cash.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CashAlipayOutBizNoTest {

    @Test
    void formatsStableOutBizNo() {
        assertEquals("C15A2", CashAlipayOutBizNo.of(15L, 2));
        assertFalse(CashAlipayOutBizNo.of(15L, 2).contains("T"));
    }
}
