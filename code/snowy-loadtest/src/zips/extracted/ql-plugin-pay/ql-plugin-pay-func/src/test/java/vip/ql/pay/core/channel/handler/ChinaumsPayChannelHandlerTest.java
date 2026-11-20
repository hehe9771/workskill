package vip.ql.pay.core.channel.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelRegistry;
import vip.ql.pay.core.util.ChinaUmsAuthUtils;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChinaumsPayChannelHandlerTest {

    @Test
    void miniPayWithoutCodeOrOpenIdFailsBeforeChannelCall() {
        ChinaumsPayChannelHandler handler = new ChinaumsPayChannelHandler();
        PayPrepareParam param = new PayPrepareParam();
        CommonException ex = assertThrows(CommonException.class, () ->
                ReflectionTestUtils.invokeMethod(handler, "resolveSubOpenId", param, "MINI"));
        assertTrue(ex.getMessage().contains("openId"));
    }

    @Test
    void miniPayUsesExistingOpenIdAsSubOpenId() {
        ChinaumsPayChannelHandler handler = new ChinaumsPayChannelHandler();
        PayPrepareParam param = new PayPrepareParam();
        param.setOpenId("openid-1");
        assertEquals("openid-1", ReflectionTestUtils.invokeMethod(handler, "resolveSubOpenId", param, "MINI"));
    }

    @Test
    void formNotifyParsesAndVerifiesCommunicationKey() {
        String body = "status=TRADE_SUCCESS&merOrderId=3N3D202610091749241354&payTime=2026-10-09+17%3A49%3A54&sign=abc";
        JSONObject parsed = AbstractChinaumsPayChannelHandler.parseNotifyBody(body);
        assertEquals("TRADE_SUCCESS", parsed.getStr("status"));
        assertEquals("2026-10-09 17:49:54", parsed.getStr("payTime"));
        java.util.Map<String, String> fields = new java.util.HashMap<>();
        fields.put("status", "TRADE_SUCCESS");
        fields.put("merOrderId", "3N3D202610091749241354");
        String sign = ChinaUmsAuthUtils.formSign(fields, "comm-key");
        assertTrue(ChinaUmsAuthUtils.verifyFormSign(fields, "comm-key", sign));
        assertEquals("SUCCESS", new ChinaumsPayChannelHandler().notifySuccessResponse());
    }

    @Test
    void notifyWithoutOrWithInvalidSignatureFailsClosed() {
        ChinaumsPayChannelHandler handler = handlerWithConfig();
        String unsigned = notifyJson("TRADE_SUCCESS").toString();

        PayChannelNotifyResult missing = handler.parseNotify(unsigned);
        PayChannelNotifyResult invalid = handler.parseNotify(
                notifyJson("TRADE_SUCCESS").set("signature", "invalid").toString());

        assertFalse(missing.isVerified());
        assertFalse(invalid.isVerified());
    }

    @Test
    void notifyWithValidBodySignatureIsVerified() {
        ChinaumsPayChannelHandler handler = handlerWithConfig();
        JSONObject json = notifyJson("TRADE_SUCCESS");
        String signature = signatureOf(ChinaUmsAuthUtils.buildAuthorization(
                "app-1", "key-1", json.getStr("timestamp"), json.getStr("nonce"), json.toString()));
        json.set("signature", signature);

        PayChannelNotifyResult result = handler.parseNotify(json.toString());

        assertTrue(result.isVerified());
        assertTrue(result.isSuccess());
        assertEquals("OT-1", result.getOutTradeNo());
    }

    @Test
    void notifyWithValidOpenBodySigHeaderIsVerified() {
        ChinaumsPayChannelHandler handler = handlerWithConfig();
        JSONObject json = JSONUtil.createObj()
                .set("merOrderId", "SYSOT-1")
                .set("seqId", "SEQ-1")
                .set("status", "TRADE_SUCCESS")
                .set("buyerPayAmount", "100");
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000L);
        String authorization = ChinaUmsAuthUtils.buildAuthorization(
                "app-1", "key-1", timestamp, "header-nonce", json.toString());

        PayChannelNotifyResult result = handler.parseNotifyWithAuthorization(json.toString(), authorization);

        assertTrue(result.isVerified());
        assertEquals(Long.parseLong(timestamp), result.getNotifyTimestamp());
    }

    @Test
    void refundNotifyMapsRefundNumberAndVerifiesSignature() {
        ChinaumsPayChannelHandler handler = handlerWithConfig();
        JSONObject json = JSONUtil.createObj()
                .set("appId", "app-1")
                .set("timestamp", String.valueOf(System.currentTimeMillis() / 1000L))
                .set("nonce", "nonce-r1")
                .set("refundOrderId", "SYSRF-1")
                .set("merOrderId", "SYSOT-1")
                .set("seqId", "SEQ-R1")
                .set("refundStatus", "SUCCESS")
                .set("refundAmount", "250");
        json.set("signature", signatureOf(ChinaUmsAuthUtils.buildAuthorization(
                "app-1", "key-1", json.getStr("timestamp"), json.getStr("nonce"), json.toString())));

        PayChannelNotifyResult result = handler.parseRefundNotify(json.toString());

        assertTrue(result.isVerified());
        assertTrue(result.isSuccess());
        assertEquals("OT-1", result.getOutTradeNo());
        assertEquals("RF-1", result.getRefundNo());
        assertEquals("2.50", result.getPayAmount());
    }

    @Test
    void refundNotifyWithInvalidSignatureFailsClosed() {
        ChinaumsPayChannelHandler handler = handlerWithConfig();
        JSONObject json = JSONUtil.createObj()
                .set("refundOrderId", "SYSRF-1")
                .set("merOrderId", "SYSOT-1")
                .set("refundStatus", "SUCCESS")
                .set("signature", "bad");

        PayChannelNotifyResult result = handler.parseRefundNotify(json.toString());

        assertFalse(result.isVerified());
    }

    @Test
    void merOrderIdKeepsPrefixedOutTradeNoInside32Bytes() {
        String merOrderId = AbstractChinaumsPayChannelHandler.merOrderId(
                "3N3D", "202610311859526646-CHINAUMS", 1L);

        assertEquals("3N3D202610311859526646-CHINAUMS", merOrderId);
        assertTrue(merOrderId.getBytes(StandardCharsets.UTF_8).length <= 32);
    }

    @Test
    void merOrderIdUsesPayOrderIdWhenStageRemainderExceeds32Bytes() {
        String outTradeNo = "202611011619294579-CHINAUMS-R";
        assertEquals(33, ("3N3D" + outTradeNo).getBytes(StandardCharsets.UTF_8).length);

        String merOrderId = AbstractChinaumsPayChannelHandler.merOrderId(
                "3N3D", outTradeNo, 2116807616419237890L);

        assertEquals("3N3D2116807616419237890", merOrderId);
        assertTrue(merOrderId.getBytes(StandardCharsets.UTF_8).length <= 32);
    }

    @Test
    void notifyOfOverflowMerOrderIdResolvesBusinessOutTradeNo() {
        ChinaumsPayChannelHandler handler = new ChinaumsPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayOrderService payOrderService = mock(PayOrderService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("CHINAUMS")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj()
                .set("appId", "app-1")
                .set("appKey", "key-1")
                .set("sysCode", "3N3D"));
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        ReflectionTestUtils.setField(handler, "payOrderService", payOrderService);
        PayOrder order = new PayOrder();
        order.setId(2116807616419237890L);
        order.setOutTradeNo("202611011619294579-CHINAUMS-R");
        when(payOrderService.getById(2116807616419237890L)).thenReturn(order);

        JSONObject json = JSONUtil.createObj()
                .set("appId", "app-1")
                .set("timestamp", String.valueOf(System.currentTimeMillis() / 1000L))
                .set("nonce", "nonce-overflow")
                .set("merOrderId", "3N3D2116807616419237890")
                .set("seqId", "SEQ-1")
                .set("status", "TRADE_SUCCESS")
                .set("buyerPayAmount", "100");
        json.set("signature", signatureOf(ChinaUmsAuthUtils.buildAuthorization(
                "app-1", "key-1", json.getStr("timestamp"), json.getStr("nonce"), json.toString())));

        PayChannelNotifyResult result = handler.parseNotify(json.toString());

        assertTrue(result.isVerified());
        assertEquals("202611011619294579-CHINAUMS-R", result.getOutTradeNo());
    }

    @Test
    void buildRefundBodyPrefixesSysCodeAndConvertsAmountToFen() {
        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-100");
        order.setMerchantId("mid-1");
        order.setTradeNo("target-1");
        order.setThirdTradeNo("seq-1");
        JSONObject cfg = JSONUtil.createObj()
                .set("sysCode", "SYS")
                .set("tid", "tid-1")
                .set("instMid", "MINIDEFAULT");

        JSONObject body = AbstractChinaumsPayChannelHandler.buildRefundBody(
                cfg, order, "RF-200", "1.50", "2026-09-02 01:00:00", "msg-1");

        assertEquals("2026-09-02 01:00:00", body.getStr("requestTimestamp"));
        assertEquals("SYSOT-100", body.getStr("merOrderId"));
        assertEquals("SYSRF-200", body.getStr("refundOrderId"));
        assertEquals("mid-1", body.getStr("mid"));
        assertEquals("tid-1", body.getStr("tid"));
        assertEquals(150, body.getInt("refundAmount"));
        assertEquals("msg-1", body.getStr("msgId"));
        assertEquals("MINIDEFAULT", body.getStr("instMid"));
        assertEquals("target-1", body.getStr("targetOrderId"));
    }

    @Test
    void buildRefundBodyFallsBackTidAndTargetOrderId() {
        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-2");
        order.setMerchantId("mid-2");
        order.setThirdTradeNo("seq-2");
        JSONObject cfg = JSONUtil.createObj().set("sysCode", "QL");

        JSONObject body = AbstractChinaumsPayChannelHandler.buildRefundBody(
                cfg, order, "RF-2", "3.00", "2026-09-02 02:00:00", "msg-2");

        assertEquals("QLOT-2", body.getStr("merOrderId"));
        assertEquals("QLRF-2", body.getStr("refundOrderId"));
        assertEquals("mid-2", body.getStr("tid"));
        assertEquals("seq-2", body.getStr("targetOrderId"));
        assertEquals(300, body.getInt("refundAmount"));
    }

    @Test
    void buildRefundBodyAuthorizationUsesOpenBodySig() {
        JSONObject body = JSONUtil.createObj().set("merOrderId", "SYSOT-100");
        String auth = ChinaUmsAuthUtils.buildAuthorization(
                "app-1", "key-1", "20260902010000", "nonce-1", body.toString());
        assertTrue(auth.startsWith("OPEN-BODY-SIG AppId=\"app-1\""));
        assertTrue(auth.contains("Timestamp=\"20260902010000\""));
        assertTrue(auth.contains("Nonce=\"nonce-1\""));
        assertTrue(auth.contains("Signature=\""));
    }

    @Test
    void resolveTradeTypeYsfPrefersYsfThenTradeTypeWithoutMiniDefault() {
        JSONObject both = JSONUtil.createObj()
                .set("ysfTradeType", "UP_MINI")
                .set("tradeType", "MINI");
        assertEquals("UP_MINI", AbstractChinaumsPayChannelHandler.resolveTradeType(both, "CHINAUMS_YSF"));

        JSONObject tradeOnly = JSONUtil.createObj().set("tradeType", "UPAPP");
        assertEquals("UPAPP", AbstractChinaumsPayChannelHandler.resolveTradeType(tradeOnly, "CHINAUMS_YSF"));

        assertNull(AbstractChinaumsPayChannelHandler.resolveTradeType(JSONUtil.createObj(), "CHINAUMS_YSF"));
        assertNull(AbstractChinaumsPayChannelHandler.resolveTradeType(null, "CHINAUMS_YSF"));
    }

    @Test
    void resolveTradeTypeHistoricChinaumsDefaultsMini() {
        assertEquals("MINI", AbstractChinaumsPayChannelHandler.resolveTradeType(JSONUtil.createObj(), "CHINAUMS"));
        assertEquals("JSAPI", AbstractChinaumsPayChannelHandler.resolveTradeType(
                JSONUtil.createObj().set("tradeType", "JSAPI"), "CHINAUMS"));
        assertEquals("MINI", AbstractChinaumsPayChannelHandler.resolveTradeType(null, "CHINAUMS"));
    }

    @Test
    void registryResolvesHistoricAndYsfPlatforms() {
        PayChannelRegistry registry = new PayChannelRegistry(List.of(
                new ChinaumsPayChannelHandler(),
                new ChinaumsYsfPayChannelHandler()));
        registry.init();

        assertEquals("CHINAUMS", registry.getRequired("CHINAUMS").platform());
        assertEquals("CHINAUMS_YSF", registry.getRequired("CHINAUMS_YSF").platform());
        assertTrue(registry.getRequired("CHINAUMS") instanceof ChinaumsPayChannelHandler);
        assertTrue(registry.getRequired("CHINAUMS_YSF") instanceof ChinaumsYsfPayChannelHandler);
        assertEquals(ChinaumsPayChannelHandler.class, registry.getRequired("CHINAUMS").getClass());
        assertEquals(ChinaumsYsfPayChannelHandler.class, registry.getRequired("CHINAUMS_YSF").getClass());
    }

    @Test
    void refundStatusMapsSuccessPendingAndFail() {
        assertTrue(AbstractChinaumsPayChannelHandler.isRefundSuccess(
                JSONUtil.createObj().set("errCode", "SUCCESS").set("refundStatus", "SUCCESS")));
        assertTrue(AbstractChinaumsPayChannelHandler.isRefundPending(
                JSONUtil.createObj().set("errCode", "0000").set("status", "UNKNOWN")));
        assertFalse(AbstractChinaumsPayChannelHandler.isRefundSuccess(
                JSONUtil.createObj().set("errCode", "SUCCESS").set("refundStatus", "UNKNOWN")));
        assertTrue(AbstractChinaumsPayChannelHandler.isRefundFail(
                JSONUtil.createObj().set("errCode", "SUCCESS").set("refundStatus", "FAIL")));
        assertTrue(AbstractChinaumsPayChannelHandler.isRefundFail(
                JSONUtil.createObj().set("errCode", "FAIL").set("errMsg", "denied")));
    }

    @Test
    void closeWithoutCloseUrlDoesNotWriteLocalPendingOrder() {
        ChinaumsYsfPayChannelHandler handler = new ChinaumsYsfPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayOrderService payOrderService = mock(PayOrderService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("CHINAUMS")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj());
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        ReflectionTestUtils.setField(handler, "payOrderService", payOrderService);

        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-close");
        order.setMerchantId("mid-1");
        order.setPayStatus(PayOrderPayStatusEnum.NO_TRADE.getValue());
        handler.close(order);

        assertEquals(PayOrderPayStatusEnum.NO_TRADE.getValue(), order.getPayStatus());
        verify(payOrderService, never()).updateById(any());
    }

    @Test
    void closeReturnsEarlyForPaidOrderBeforeChannelCall() {
        ChinaumsPayChannelHandler handler = new ChinaumsPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayOrderService payOrderService = mock(PayOrderService.class);
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        ReflectionTestUtils.setField(handler, "payOrderService", payOrderService);

        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-close-paid-http");
        order.setMerchantId("mid-1");
        order.setPayStatus("SUCCESS");
        handler.close(order);

        assertEquals("SUCCESS", order.getPayStatus());
        verify(routingService, never()).requireConfig(any());
        verify(payOrderService, never()).updateById(any());
    }

    @Test
    void closeWithoutCloseUrlDoesNotOverwritePaidOrder() {
        ChinaumsPayChannelHandler handler = new ChinaumsPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayOrderService payOrderService = mock(PayOrderService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("CHINAUMS")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj());
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        ReflectionTestUtils.setField(handler, "payOrderService", payOrderService);

        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-close-paid");
        order.setMerchantId("mid-1");
        order.setPayStatus("SUCCESS");
        handler.close(order);

        assertEquals("SUCCESS", order.getPayStatus());
        verify(payOrderService, never()).updateById(any());
    }

    private static ChinaumsPayChannelHandler handlerWithConfig() {
        ChinaumsPayChannelHandler handler = new ChinaumsPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("CHINAUMS")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj()
                .set("appId", "app-1")
                .set("appKey", "key-1")
                .set("sysCode", "SYS"));
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        return handler;
    }

    private static JSONObject notifyJson(String status) {
        return JSONUtil.createObj()
                .set("appId", "app-1")
                .set("timestamp", String.valueOf(System.currentTimeMillis() / 1000L))
                .set("nonce", "nonce-1")
                .set("merOrderId", "SYSOT-1")
                .set("seqId", "SEQ-1")
                .set("status", status)
                .set("buyerPayAmount", "100");
    }

    private static String signatureOf(String authorization) {
        String marker = "Signature=\"";
        int start = authorization.indexOf(marker) + marker.length();
        return authorization.substring(start, authorization.indexOf('"', start));
    }
}
