package vip.ql.pay.modular.channel.support;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayMethodPlatformGroupsTest {

    @Test
    void wechatGroupOrder() {
        assertEquals(
                List.of("LESHUA_WX", "SAOMAFU", "JOINPAY_WX", "CHINAUMS", "WXPAY"),
                PayMethodPlatformGroups.platformsOf("WECHAT"));
    }

    @Test
    void alipayGroupOrder() {
        assertEquals(
                List.of("LESHUA_ALI", "SAOMAFU_ALI", "JOINPAY_ALI", "ALIPAY"),
                PayMethodPlatformGroups.platformsOf("ALIPAY"));
    }

    @Test
    void balanceIsSelfAndOthersEmpty() {
        assertEquals(List.of("BALANCE"), PayMethodPlatformGroups.platformsOf("BALANCE"));
        assertTrue(PayMethodPlatformGroups.platformsOf("CHINAUMS_YSF").isEmpty());
        assertTrue(PayMethodPlatformGroups.platformsOf("FAST_MONEY").isEmpty());
        assertTrue(PayMethodPlatformGroups.platformsOf("FAST_ALIPAY").isEmpty());
        assertTrue(PayMethodPlatformGroups.platformsOf("QUICK_PAY").isEmpty());
        assertTrue(PayMethodPlatformGroups.platformsOf("ZJZF").isEmpty());
        assertTrue(PayMethodPlatformGroups.platformsOf("JOINPAY").isEmpty());
        assertTrue(PayMethodPlatformGroups.platformsOf(null).isEmpty());
    }
}
