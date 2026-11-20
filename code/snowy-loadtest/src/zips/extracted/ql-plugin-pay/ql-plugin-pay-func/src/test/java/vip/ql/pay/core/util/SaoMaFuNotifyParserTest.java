package vip.ql.pay.core.util;

import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.Test;
import vip.ql.pay.core.channel.PayChannelNotifyResult;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaoMaFuNotifyParserTest {

    private static final String MSG_KEY = "12345678";
    private static final String SIGN_KEY = "test-sign-key";

    @Test
    void plainJsonIsNotVerified() {
        String body = "{\"payStatus\":\"SUCCESS\",\"outTradeNo\":\"T1\",\"orderAmount\":\"1.00\"}";
        PayChannelNotifyResult result = SaoMaFuNotifyParser.parse(body, MSG_KEY, SIGN_KEY, "SAOMAFU");
        assertFalse(result.isVerified());
        assertFalse(result.isSuccess() && result.isVerified());
    }

    @Test
    void signedEnvelopeIsVerified() {
        String plain = "{\"payStatus\":\"SUCCESS\",\"outTradeNo\":\"T1\",\"orderNo\":\"O1\",\"orderAmount\":\"1.00\"}";
        Map<String, String> envelope = new HashMap<>();
        envelope.put("charset", "UTF-8");
        envelope.put("version", "1.0");
        envelope.put("signType", "SHA256");
        envelope.put("platformMercCode", "M1");
        envelope.put("nonce", "n1");
        envelope.put("reqData", plain);
        envelope.put("sign", SaoMaFuCryptoUtils.signEnvelope(envelope, SIGN_KEY));
        envelope.put("reqData", SaoMaFuCryptoUtils.desEncryptBase64(plain, MSG_KEY));
        PayChannelNotifyResult result = SaoMaFuNotifyParser.parse(
                JSONUtil.toJsonStr(envelope), MSG_KEY, SIGN_KEY, "SAOMAFU");
        assertTrue(result.isVerified());
        assertTrue(result.isSuccess());
    }

    @Test
    void signedRefundEnvelopeMapsOrderAndRefundNumbers() {
        String plain = "{\"refundStatus\":\"SUCCESS\",\"payOrderNo\":\"PAY-1\","
                + "\"outTradeNo\":\"RF-1\",\"refundNo\":\"CHANNEL-R1\",\"refundAmount\":\"3.20\"}";
        Map<String, String> envelope = new HashMap<>();
        envelope.put("charset", "UTF-8");
        envelope.put("version", "1.0");
        envelope.put("signType", "SHA256");
        envelope.put("platformMercCode", "M1");
        envelope.put("nonce", "n2");
        envelope.put("reqData", plain);
        envelope.put("sign", SaoMaFuCryptoUtils.signEnvelope(envelope, SIGN_KEY));
        envelope.put("reqData", SaoMaFuCryptoUtils.desEncryptBase64(plain, MSG_KEY));

        PayChannelNotifyResult result = SaoMaFuNotifyParser.parseRefund(
                JSONUtil.toJsonStr(envelope), MSG_KEY, SIGN_KEY, "SAOMAFU");

        assertTrue(result.isVerified());
        assertTrue(result.isSuccess());
        assertEquals("PAY-1", result.getOutTradeNo());
        assertEquals("RF-1", result.getRefundNo());
        assertEquals("CHANNEL-R1", result.getTradeNo());
    }

    @Test
    void invalidRefundEnvelopeFailsClosed() {
        String body = "{\"refundStatus\":\"SUCCESS\",\"payOrderNo\":\"PAY-1\",\"outTradeNo\":\"RF-1\"}";

        PayChannelNotifyResult result = SaoMaFuNotifyParser.parseRefund(
                body, MSG_KEY, SIGN_KEY, "SAOMAFU");

        assertFalse(result.isVerified());
    }
}
