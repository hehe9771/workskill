package vip.ql.pay.modular.channel.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PayPluginConfigMaskTest {

    @Test
    void masksApiKeyAndKeepsLastFour() {
        String masked = PayPluginConfigMask.mask("{\"apiKey\":\"sk_live_secret1234\",\"shop_no\":\"S1\"}");
        assertFalse(masked.contains("sk_live_secret1234"));
        assertFalse(masked.contains("secret"));
        org.junit.jupiter.api.Assertions.assertTrue(masked.contains("****1234"));
        org.junit.jupiter.api.Assertions.assertTrue(masked.contains("S1"));
    }

    @Test
    void mergeKeepsStoredSecretWhenClientSendsMask() {
        String stored = "{\"api_key\":\"sk_live_secret1234\",\"shop_no\":\"S1\"}";
        String incoming = "{\"api_key\":\"****1234\",\"shop_no\":\"S2\"}";
        String merged = PayPluginConfigMask.mergeSecrets(incoming, stored);
        assertEquals("sk_live_secret1234", cn.hutool.json.JSONUtil.parseObj(merged).getStr("api_key"));
        assertEquals("S2", cn.hutool.json.JSONUtil.parseObj(merged).getStr("shop_no"));
    }
}
