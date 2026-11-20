package vip.ql.pay.api.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PayPlatformEnumTest {

    @Test
    void ofJoinpayWx() {
        assertEquals("JOINPAY_WX", PayPlatformEnum.of("JOINPAY_WX").getValue());
        assertEquals("JOINPAY_ALI", PayPlatformEnum.of("JOINPAY_ALI").getValue());
        assertEquals("CHINAUMS_YSF", PayPlatformEnum.of("CHINAUMS_YSF").getValue());
    }
}
