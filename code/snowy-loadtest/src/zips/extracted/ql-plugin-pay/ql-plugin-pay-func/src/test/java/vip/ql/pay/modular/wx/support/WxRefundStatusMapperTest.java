package vip.ql.pay.modular.wx.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WxRefundStatusMapperTest {

    @Test
    void mapsClosedAndAbnormalToFail() {
        assertEquals("REFUND_FAIL", WxRefundStatusMapper.map("CLOSE"));
        assertEquals("REFUND_FAIL", WxRefundStatusMapper.map("CLOSED"));
        assertEquals("REFUND_FAIL", WxRefundStatusMapper.map("ABNORMAL"));
        assertEquals("REFUND_FAIL", WxRefundStatusMapper.map(null));
    }

    @Test
    void keepsProcessingPending() {
        assertEquals("REFUND_PENDING", WxRefundStatusMapper.map("PROCESSING"));
    }

    @Test
    void mapsSuccess() {
        assertEquals("REFUND_SUCCESS", WxRefundStatusMapper.map("SUCCESS"));
    }
}
