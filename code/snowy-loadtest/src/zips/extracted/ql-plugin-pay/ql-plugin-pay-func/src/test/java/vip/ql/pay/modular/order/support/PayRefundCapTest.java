package vip.ql.pay.modular.order.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayRefundCapTest {

    @Test
    void rejectsWhenActivePlusRequestedExceedsPaid() {
        CommonException ex = assertThrows(CommonException.class, () ->
                PayRefundCap.assertWithinPaid(new BigDecimal("100.00"), new BigDecimal("80.00"), new BigDecimal("30.00")));
        assertTrue(ex.getMessage().contains("超过剩余可退"));
    }

    @Test
    void allowsRefundThatFitsRemaining() {
        PayRefundCap.assertWithinPaid(new BigDecimal("100.00"), new BigDecimal("80.00"), new BigDecimal("20.00"));
    }

    @Test
    void reusesPendingRefundNoInsteadOfMintingAnother() {
        assertEquals("9001", PayRefundCap.resolveOutRefundNo(null, "9001"));
    }

    @Test
    void rejectsANewRefundWhileAnotherIsPending() {
        assertThrows(CommonException.class, () -> PayRefundCap.resolveOutRefundNo("9002", "9001"));
    }
}
