package vip.ql.pay.api.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WxTransactionIdsTest {

    @Test
    void prefersDirectWxPayTradeNo() {
        assertEquals("4200001", WxTransactionIds.resolve("WXPAY", "4200001", null));
    }

    @Test
    void readsTransactionIdFromNotify() {
        String notify = "{\"transaction_id\":\"4200001234567890\",\"trade_state\":\"SUCCESS\"}";
        assertEquals("4200001234567890", WxTransactionIds.resolve("LESHUA", "LS123", notify));
    }

    @Test
    void ignoresNonWechatTradeNo() {
        assertNull(WxTransactionIds.resolve("ALIPAY", "202610270001", null));
    }
}
