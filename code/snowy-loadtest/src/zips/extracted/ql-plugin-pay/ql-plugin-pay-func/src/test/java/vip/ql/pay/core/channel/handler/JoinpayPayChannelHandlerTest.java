package vip.ql.pay.core.channel.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelRegistry;
import vip.ql.pay.core.util.JoinPaySignUtils;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JoinpayPayChannelHandlerTest {

    private static final String API_KEY = "joinpay-test-key";

    @Test
    void buildRefundFormUsesVersion23AndSignsWithJoinPayUtils() {
        JSONObject cfg = JSONUtil.createObj()
                .set("apiKey", API_KEY)
                .set("RefundNotifyUrl", "https://pay.example/notify/JOINPAY_WX/refund")
                .set("FundsAccount", "SETTLED");

        Map<String, Object> form = AbstractJoinpayPayChannelHandler.buildRefundForm(
                "mch-1", "OT-100", "RF-200", "1.50", cfg);

        assertEquals("2.3", form.get("p0_Version"));
        assertEquals("mch-1", form.get("p1_MerchantNo"));
        assertEquals("OT-100", form.get("p2_OrderNo"));
        assertEquals("RF-200", form.get("p3_RefundOrderNo"));
        assertEquals("1.50", form.get("p4_RefundAmount"));
        assertEquals("https://pay.example/notify/JOINPAY_WX/refund", form.get("p6_NotifyUrl"));
        assertEquals("SETTLED", form.get("pa_FundsAccount"));
        String expectedSign = JoinPaySignUtils.sign(
                "2.3" + "mch-1" + "OT-100" + "RF-200" + "1.50" + ""
                        + "https://pay.example/notify/JOINPAY_WX/refund" + "SETTLED",
                API_KEY);
        assertEquals(expectedSign, form.get("hmac"));
    }

    @Test
    void buildRefundFormOmitsBlankOptionalFieldsFromSign() {
        JSONObject cfg = JSONUtil.createObj().set("apiKey", API_KEY);

        Map<String, Object> form = AbstractJoinpayPayChannelHandler.buildRefundForm(
                "mch-2", "OT-2", "RF-2", "3.00", cfg);

        assertFalse(form.containsKey("p6_NotifyUrl") && form.get("p6_NotifyUrl") != null
                && !String.valueOf(form.get("p6_NotifyUrl")).isBlank());
        assertFalse(form.containsKey("pa_FundsAccount") && form.get("pa_FundsAccount") != null
                && !String.valueOf(form.get("pa_FundsAccount")).isBlank());
        String expectedSign = JoinPaySignUtils.sign(
                "2.3" + "mch-2" + "OT-2" + "RF-2" + "3.00" + "" + "" + "", API_KEY);
        assertEquals(expectedSign, form.get("hmac"));
    }

    @Test
    void resolveFrpCodePrefersExplicitFrpCode() {
        JSONObject cfg = JSONUtil.createObj()
                .set("FrpCode", "WEIXIN_XCX")
                .set("defaultWxFrpCode", "WEIXIN_H5")
                .set("defaultAliFrpCode", "ALIPAY_H5");

        assertEquals("WEIXIN_XCX", AbstractJoinpayPayChannelHandler.resolveFrpCode(cfg, "JOINPAY_WX"));
        assertEquals("WEIXIN_XCX", AbstractJoinpayPayChannelHandler.resolveFrpCode(cfg, "JOINPAY_ALI"));
        assertEquals("WEIXIN_XCX", AbstractJoinpayPayChannelHandler.resolveFrpCode(cfg, "JOINPAY"));
    }

    @Test
    void resolveFrpCodeFallsBackToWxAndAliDefaults() {
        JSONObject cfg = JSONUtil.createObj()
                .set("defaultWxFrpCode", "WEIXIN_GZH")
                .set("defaultAliFrpCode", "ALIPAY_NATIVE");

        assertEquals("WEIXIN_GZH", AbstractJoinpayPayChannelHandler.resolveFrpCode(cfg, "JOINPAY_WX"));
        assertEquals("ALIPAY_NATIVE", AbstractJoinpayPayChannelHandler.resolveFrpCode(cfg, "JOINPAY_ALI"));
    }

    @Test
    void resolveFrpCodeThrowsWhenStillBlank() {
        JSONObject cfg = JSONUtil.createObj().set("defaultWxFrpCode", "WEIXIN_GZH");

        CommonException wxBlank = assertThrows(CommonException.class,
                () -> AbstractJoinpayPayChannelHandler.resolveFrpCode(JSONUtil.createObj(), "JOINPAY_WX"));
        assertEquals("汇聚未配置 FrpCode", wxBlank.getMessage());

        CommonException aliUsesWxDefault = assertThrows(CommonException.class,
                () -> AbstractJoinpayPayChannelHandler.resolveFrpCode(cfg, "JOINPAY_ALI"));
        assertEquals("汇聚未配置 FrpCode", aliUsesWxDefault.getMessage());
    }

    @Test
    void resolveFrpCodeAllowsBlankForHistoricJoinpay() {
        JSONObject cfg = JSONUtil.createObj().set("defaultWxFrpCode", "WEIXIN_GZH");

        assertEquals("", AbstractJoinpayPayChannelHandler.resolveFrpCode(JSONUtil.createObj(), "JOINPAY"));
        assertEquals("", AbstractJoinpayPayChannelHandler.resolveFrpCode(cfg, "JOINPAY"));
        assertEquals("", AbstractJoinpayPayChannelHandler.resolveFrpCode(null, "JOINPAY"));
    }

    @Test
    void registryResolvesSplitJoinpayPlatforms() {
        PayChannelRegistry registry = new PayChannelRegistry(List.of(
                new JoinpayPayChannelHandler(),
                new JoinpayWxPayChannelHandler(),
                new JoinpayAliPayChannelHandler()));
        registry.init();

        assertEquals("JOINPAY_WX", registry.getRequired("JOINPAY_WX").platform());
        assertEquals("JOINPAY_ALI", registry.getRequired("JOINPAY_ALI").platform());
        assertEquals("JOINPAY", registry.getRequired("JOINPAY").platform());
        assertTrue(registry.getRequired("JOINPAY_WX") instanceof JoinpayWxPayChannelHandler);
        assertTrue(registry.getRequired("JOINPAY_ALI") instanceof JoinpayAliPayChannelHandler);
    }

    @Test
    void parseRefundNotifyReadsRefundTrxNoAndRaStatus() {
        JoinpayWxPayChannelHandler handler = new JoinpayWxPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("JOINPAY")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj().set("apiKey", API_KEY));
        ReflectionTestUtils.setField(handler, "routingService", routingService);

        String sign = JoinPaySignUtils.sign(
                "2.3" + "mch-1" + "OT-100" + "RF-200" + "1.50" + "JP-R-9"
                        + "" + "" + "" + "100" + "100" + "" + "" + "",
                API_KEY);
        String body = JSONUtil.createObj()
                .set("r0_Version", "2.3")
                .set("r1_MerchantNo", "mch-1")
                .set("r2_OrderNo", "OT-100")
                .set("r3_RefundOrderNo", "RF-200")
                .set("r4_RefundAmount", "1.50")
                .set("r5_RefundTrxNo", "JP-R-9")
                .set("ra_Status", "100")
                .set("rb_Code", "100")
                .set("hmac", sign)
                .toString();

        PayChannelNotifyResult result = handler.parseRefundNotify(body);
        assertTrue(result.isVerified());
        assertTrue(result.isSuccess());
        assertEquals("OT-100", result.getOutTradeNo());
        assertEquals("JP-R-9", result.getTradeNo());
        assertEquals("JP-R-9", result.getThirdTradeNo());
        assertEquals("1.50", result.getPayAmount());
        assertEquals("JOINPAY_WX", result.getPayPlatform());
        assertEquals("JOINPAY", result.getChannelCode());
    }

    @Test
    void closeWithoutCloseUrlDoesNotWriteLocalPendingOrder() {
        JoinpayAliPayChannelHandler handler = new JoinpayAliPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayOrderService payOrderService = mock(PayOrderService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("JOINPAY")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj().set("apiKey", API_KEY));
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
    void closeWithoutCloseUrlDoesNotOverwritePaidOrder() {
        JoinpayAliPayChannelHandler handler = new JoinpayAliPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayOrderService payOrderService = mock(PayOrderService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("JOINPAY")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj().set("apiKey", API_KEY));
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        ReflectionTestUtils.setField(handler, "payOrderService", payOrderService);

        PayOrder order = new PayOrder();
        order.setOutTradeNo("OT-close-paid");
        order.setMerchantId("mch-1");
        order.setPayStatus("SUCCESS");
        handler.close(order);

        assertEquals("SUCCESS", order.getPayStatus());
        verify(payOrderService, never()).updateById(any());
    }

    @Test
    void isCloseSuccessRequiresRaStatus100AndRbCodeWhenPresent() {
        assertTrue(AbstractJoinpayPayChannelHandler.isCloseSuccess(
                JSONUtil.createObj().set("ra_Status", "100")));
        assertTrue(AbstractJoinpayPayChannelHandler.isCloseSuccess(
                JSONUtil.createObj().set("ra_Status", "100").set("rb_Code", "100")));

        assertFalse(AbstractJoinpayPayChannelHandler.isCloseSuccess(null));
        assertFalse(AbstractJoinpayPayChannelHandler.isCloseSuccess(JSONUtil.createObj()));
        assertFalse(AbstractJoinpayPayChannelHandler.isCloseSuccess(
                JSONUtil.createObj().set("ra_Code", "100")));
        assertFalse(AbstractJoinpayPayChannelHandler.isCloseSuccess(
                JSONUtil.createObj().set("ra_Status", "101")));
        assertFalse(AbstractJoinpayPayChannelHandler.isCloseSuccess(
                JSONUtil.createObj().set("ra_Status", "100").set("rb_Code", "101")));
    }

    @Test
    void parseRefundNotifyFormUrlDecodesValuesBeforeSign() {
        JoinpayWxPayChannelHandler handler = new JoinpayWxPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("JOINPAY")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj().set("apiKey", API_KEY));
        ReflectionTestUtils.setField(handler, "routingService", routingService);

        String refundTrxNo = "JP+R/9";
        String sign = JoinPaySignUtils.sign(
                "2.3" + "mch-1" + "OT-100" + "RF-200" + "1.50" + refundTrxNo
                        + "" + "" + "" + "100" + "100" + "" + "" + "",
                API_KEY);
        String body = formBody(Map.of(
                "r0_Version", "2.3",
                "r1_MerchantNo", "mch-1",
                "r2_OrderNo", "OT-100",
                "r3_RefundOrderNo", "RF-200",
                "r4_RefundAmount", "1.50",
                "r5_RefundTrxNo", refundTrxNo,
                "ra_Status", "100",
                "rb_Code", "100",
                "hmac", sign));

        PayChannelNotifyResult result = handler.parseRefundNotify(body);
        assertTrue(result.isVerified());
        assertTrue(result.isSuccess());
        assertEquals("OT-100", result.getOutTradeNo());
        assertEquals(refundTrxNo, result.getTradeNo());
        assertEquals(refundTrxNo, result.getThirdTradeNo());
    }

    @Test
    void parsePayNotifyFormUrlDecodesValuesBeforeSign() {
        JoinpayPayChannelHandler handler = new JoinpayPayChannelHandler();
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("JOINPAY")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj().set("apiKey", API_KEY));
        ReflectionTestUtils.setField(handler, "routingService", routingService);

        String trxNo = "JP+T/8";
        String sign = JoinPaySignUtils.sign(
                "2.6" + "mch-1" + "OT-100" + "1.50" + "1" + ""
                        + "100" + trxNo + "" + "",
                API_KEY);
        String body = formBody(Map.of(
                "r0_Version", "2.6",
                "r1_MerchantNo", "mch-1",
                "r2_OrderNo", "OT-100",
                "r3_Amount", "1.50",
                "r4_Cur", "1",
                "r6_Status", "100",
                "r7_TrxNo", trxNo,
                "hmac", sign));

        PayChannelNotifyResult result = handler.parseNotify(body);
        assertTrue(result.isVerified());
        assertTrue(result.isSuccess());
        assertEquals("OT-100", result.getOutTradeNo());
        assertEquals(trxNo, result.getThirdTradeNo());
        assertEquals("1.50", result.getPayAmount());
    }

    private static String formBody(Map<String, String> fields) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : fields.entrySet()) {
            if (!sb.isEmpty()) {
                sb.append('&');
            }
            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    .append('=')
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return sb.toString();
    }
}
