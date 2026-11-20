package vip.ql.pay.core.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayNotifySecurityUtilsTest {

    @Test
    void blankTimestampIsRejected() {
        assertFalse(PayNotifySecurityUtils.timestampWithinSkew(null));
        assertFalse(PayNotifySecurityUtils.timestampWithinSkew(0L));
        assertFalse(PayNotifySecurityUtils.timestampWithinSkew(-1L));
    }

    @Test
    void nowEpochSecondsIsWithinSkew() {
        assertTrue(PayNotifySecurityUtils.timestampWithinSkew(PayNotifySecurityUtils.nowEpochSeconds()));
    }
}
