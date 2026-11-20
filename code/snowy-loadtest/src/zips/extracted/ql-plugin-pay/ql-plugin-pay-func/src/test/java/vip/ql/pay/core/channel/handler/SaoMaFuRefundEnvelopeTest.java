package vip.ql.pay.core.channel.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.util.SaoMaFuCryptoUtils;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SaoMaFuRefundEnvelopeTest {

    private static final String MSG_KEY = "12345678";
    private static final String SIGN_KEY = "test-sign-key";

    @Test
    void refundPlainJsonUsesJingweiPayOrderNoOutTradeNoAndRefundAmount() {
        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-100");
        order.setMerchantId("mch-1");
        order.setThirdTradeNo("SMF-9");
        JSONObject cfg = JSONUtil.createObj()
                .set("mercCode", "MER-1")
                .set("refund_notify_url", "https://pay.example/notify/SAOMAFU/refund");

        JSONObject plain = AbstractSaoMaFuPayChannelHandler.buildRefundPlain(order, "RF-200", "1.50", cfg);

        assertEquals("OT-100", plain.getStr("payOrderNo"));
        assertEquals("RF-200", plain.getStr("outTradeNo"));
        assertEquals("1.50", plain.getStr("refundAmount"));
        assertEquals("MER-1", plain.getStr("mercCode"));
        assertNull(plain.get("orderAmount"));
        assertFalse(plain.containsKey("orderAmount"));
        assertNotEquals("1.50", plain.getStr("orderAmount"));
        assertNotEquals("SMF-9", plain.getStr("payOrderNo"));
    }

    @Test
    void refundEnvelopeEncryptsPlainJsonWithDesAndSha256() {
        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-100");
        order.setMerchantId("mch-1");
        JSONObject cfg = JSONUtil.createObj()
                .set("version", "1.0")
                .set("msgKey", MSG_KEY)
                .set("signKey", SIGN_KEY);

        String plain = AbstractSaoMaFuPayChannelHandler.buildRefundPlain(order, "RF-200", "1.50", cfg).toString();
        Map<String, String> envelope = AbstractSaoMaFuPayChannelHandler.buildSignedEnvelope(
                cfg, "MER-1", plain, "n1", SIGN_KEY, MSG_KEY);

        assertNotEquals(plain, envelope.get("reqData"));
        JSONObject decrypted = JSONUtil.parseObj(
                SaoMaFuCryptoUtils.desDecryptBase64(envelope.get("reqData"), MSG_KEY));
        assertEquals("OT-100", decrypted.getStr("payOrderNo"));
        assertEquals("RF-200", decrypted.getStr("outTradeNo"));
        assertEquals("1.50", decrypted.getStr("refundAmount"));
        assertNull(decrypted.get("orderAmount"));

        Map<String, String> verifyEnv = new HashMap<>(envelope);
        verifyEnv.put("reqData", plain);
        assertTrue(SaoMaFuCryptoUtils.verifyEnvelope(verifyEnv, SIGN_KEY, envelope.get("sign")));
        assertEquals("UTF-8", envelope.get("charset"));
        assertEquals("01", envelope.get("signType"));
        assertEquals("01", envelope.get("encType"));
        assertEquals("MER-1", envelope.get("platformMercCode"));
    }

    @Test
    void wechatAppIdPrefersChannelConfigThenWxPayConfig() {
        JSONObject cfg = JSONUtil.createObj().set("appId", "wx-from-channel");
        assertEquals("wx-from-channel", AbstractSaoMaFuPayChannelHandler.resolveWechatAppId(cfg, "wx-from-dev"));
        assertEquals("wx-from-dev", AbstractSaoMaFuPayChannelHandler.resolveWechatAppId(JSONUtil.createObj(), "wx-from-dev"));
    }

    @Test
    void clientTypeUsesPublicForMpAndMiniForWx() {
        PayPrepareParam mp = new PayPrepareParam();
        mp.setPaySource("mp");
        assertEquals("PUBLIC", AbstractSaoMaFuPayChannelHandler.resolveClientType(JSONUtil.createObj(), mp));
        PayPrepareParam wx = new PayPrepareParam();
        wx.setPaySource("wx");
        assertEquals("MINI", AbstractSaoMaFuPayChannelHandler.resolveClientType(JSONUtil.createObj(), wx));
        assertEquals("PUBLIC", AbstractSaoMaFuPayChannelHandler.resolveClientType(
                JSONUtil.createObj().set("clientType", "PUBLIC"), wx));
    }

    @Test
    void cashierFieldErrorIsNotASuccessfulPrepay() {
        JSONObject rejected = JSONUtil.createObj()
                .set("respCode", "PAY0001")
                .set("respMsg", "字段错误，终端IP不能为空");

        CommonException ex = assertThrows(CommonException.class,
                () -> AbstractSaoMaFuPayChannelHandler.assertCashierAccepted(rejected));

        assertEquals("字段错误，终端IP不能为空", ex.getMsg());
    }

    @Test
    void wechatPayWithoutCodeOrOpenIdFailsBeforeChannelCall() {
        SaoMaFuPayChannelHandler handler = new SaoMaFuPayChannelHandler();
        PayPrepareParam param = new PayPrepareParam();
        CommonException ex = assertThrows(CommonException.class, () ->
                ReflectionTestUtils.invokeMethod(handler, "resolveOpenId", param, "WECHAT_JS_PAY"));
        assertTrue(ex.getMessage().contains("openId"));
    }

    @Test
    void refundRequiresRefundUrlFromCfg() {
        SaoMaFuPayChannelHandler handler = new SaoMaFuPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("SAOMAFU")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj()
                .set("msgKey", MSG_KEY)
                .set("signKey", SIGN_KEY));
        ReflectionTestUtils.setField(handler, "routingService", routingService);

        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-100");
        order.setMerchantId("mch-1");
        CommonException ex = assertThrows(CommonException.class, () -> handler.refund(order, "1.00"));
        assertEquals("扫码富未配置 refund_url", ex.getMessage());
    }

    @Test
    void closeSkipsHttpWhenNotPendingPay() {
        SaoMaFuAliPayChannelHandler handler = new SaoMaFuAliPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayOrderService payOrderService = mock(PayOrderService.class);
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        ReflectionTestUtils.setField(handler, "payOrderService", payOrderService);

        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-close-paid");
        order.setMerchantId("mch-1");
        order.setPayStatus("SUCCESS");
        handler.close(order);

        assertEquals("SUCCESS", order.getPayStatus());
        verify(routingService, never()).requireConfig(any());
        verify(payOrderService, never()).updateById(any());
    }

    @Test
    void closeWithoutCloseUrlDoesNotWriteLocalPendingOrder() {
        SaoMaFuPayChannelHandler handler = new SaoMaFuPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayOrderService payOrderService = mock(PayOrderService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("SAOMAFU")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj()
                .set("msgKey", MSG_KEY)
                .set("signKey", SIGN_KEY));
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        ReflectionTestUtils.setField(handler, "payOrderService", payOrderService);

        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-close");
        order.setMerchantId("mch-1");
        order.setPayStatus(PayOrderPayStatusEnum.NO_TRADE.getValue());
        handler.close(order);

        assertEquals(PayOrderPayStatusEnum.NO_TRADE.getValue(), order.getPayStatus());
        verify(payOrderService, never()).updateById(any());
    }

    @Test
    void refundStatusMapsRequestSuccess() {
        assertTrue(AbstractSaoMaFuPayChannelHandler.isRefundSuccess(
                JSONUtil.createObj().set("refundStatus", "REQUEST_SUCCESS")));
        assertTrue(AbstractSaoMaFuPayChannelHandler.isRefundSuccess(
                JSONUtil.createObj().set("refundStatus", "SUCCESS")));
        assertTrue(AbstractSaoMaFuPayChannelHandler.isRefundPending(
                JSONUtil.createObj().set("refundStatus", "PROCESSING")));
    }

    @Test
    void decryptResponseRejectsFailedEnvelopeVerify() {
        String plain = "{\"refundStatus\":\"SUCCESS\"}";
        Map<String, String> envelope = signedResponseEnvelope(plain);
        envelope.put("sign", "DEADBEEF");
        CommonException ex = assertThrows(CommonException.class, () ->
                AbstractSaoMaFuPayChannelHandler.decryptResponse(
                        JSONUtil.toJsonStr(envelope), MSG_KEY, SIGN_KEY));
        assertTrue(ex.getMessage().contains("验签"));
        assertFalse(AbstractSaoMaFuPayChannelHandler.isRefundSuccess(
                JSONUtil.parseObj(JSONUtil.toJsonStr(envelope))));
        assertFalse(AbstractSaoMaFuPayChannelHandler.isCloseSuccess(
                JSONUtil.parseObj(JSONUtil.toJsonStr(envelope))));
    }

    @Test
    void decryptResponseRejectsWhenEnvelopeVerifyThrows() {
        String plain = "{\"refundStatus\":\"SUCCESS\",\"payStatus\":\"CLOSED\"}";
        Map<String, String> envelope = signedResponseEnvelope(plain);
        try (MockedStatic<SaoMaFuCryptoUtils> crypto = mockStatic(SaoMaFuCryptoUtils.class, CALLS_REAL_METHODS)) {
            crypto.when(() -> SaoMaFuCryptoUtils.verifyEnvelope(any(), anyString(), anyString()))
                    .thenThrow(new IllegalStateException("verify boom"));
            CommonException ex = assertThrows(CommonException.class, () ->
                    AbstractSaoMaFuPayChannelHandler.decryptResponse(
                            JSONUtil.toJsonStr(envelope), MSG_KEY, SIGN_KEY));
            assertTrue(ex.getMessage().contains("验签"));
        }
    }

    private static Map<String, String> signedResponseEnvelope(String plain) {
        Map<String, String> envelope = new HashMap<>();
        envelope.put("charset", "UTF-8");
        envelope.put("version", "1.0");
        envelope.put("signType", "SHA256");
        envelope.put("platformMercCode", "MER-1");
        envelope.put("nonce", "n1");
        envelope.put("respData", plain);
        envelope.put("sign", SaoMaFuCryptoUtils.signEnvelope(envelope, SIGN_KEY));
        envelope.put("respData", SaoMaFuCryptoUtils.desEncryptBase64(plain, MSG_KEY));
        return envelope;
    }
}
