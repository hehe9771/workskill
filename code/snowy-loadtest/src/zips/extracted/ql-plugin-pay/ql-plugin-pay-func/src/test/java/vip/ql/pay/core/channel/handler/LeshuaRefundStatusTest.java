package vip.ql.pay.core.channel.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.client.LeshuaPayClient;
import vip.ql.pay.core.util.PayMd5SignUtils;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderRefundService;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LeshuaRefundStatusTest {

    private static final String KEY = "test-key";

    private PayChannelRoutingService routingService;
    private LeshuaPayClient client;
    private PayOrderRefundService refundService;
    private PayRefundApplyHelper refundHelper;

    @BeforeEach
    void setUp() {
        routingService = mock(PayChannelRoutingService.class);
        client = mock(LeshuaPayClient.class);
        refundService = mock(PayOrderRefundService.class);
        refundHelper = new PayRefundApplyHelper();
        ReflectionTestUtils.setField(refundHelper, "payOrderRefundService", refundService);

        PayPluginConfig config = new PayPluginConfig();
        when(routingService.requireConfig("LESHUA")).thenReturn(config);
        when(routingService.parseConfig(config)).thenReturn(JSONUtil.createObj()
                .set("key", KEY)
                .set("refund_url", "https://example.test/refund"));
    }

    @Test
    void wxRefundNotifyUsesStatus11WhilePayNotifyStillUsesStatus2() {
        LeshuaWxPayChannelHandler handler = wxHandler();

        PayChannelNotifyResult refund = handler.parseRefundNotify(signedBody("11"));
        PayChannelNotifyResult legacyRefundStatus = handler.parseRefundNotify(signedBody("2"));
        PayChannelNotifyResult pay = handler.parseNotify(signedBody("2"));

        assertTrue(refund.isVerified());
        assertTrue(refund.isSuccess());
        assertFalse(legacyRefundStatus.isSuccess());
        assertTrue(pay.isSuccess());
    }

    @Test
    void aliRefundNotifyUsesStatus11WhilePayNotifyStillUsesStatus2() {
        LeshuaAliPayChannelHandler handler = aliHandler();

        PayChannelNotifyResult refund = handler.parseRefundNotify(signedBody("11"));
        PayChannelNotifyResult legacyRefundStatus = handler.parseRefundNotify(signedBody("2"));
        PayChannelNotifyResult pay = handler.parseNotify(signedBody("2"));

        assertTrue(refund.isVerified());
        assertTrue(refund.isSuccess());
        assertFalse(legacyRefundStatus.isSuccess());
        assertTrue(pay.isSuccess());
    }

    @ParameterizedTest
    @CsvSource({
            "wx,10,pending",
            "wx,11,success",
            "wx,12,fail",
            "ali,10,pending",
            "ali,11,success",
            "ali,12,fail"
    })
    void channelRefundResultMapsLeshuaStatuses(String platform, String channelStatus, String expected) {
        when(client.refund(anyString(), anyString(), anyString(), any())).thenReturn(
                JSONUtil.createObj()
                        .set("error_code", "0")
                        .set("status", channelStatus)
                        .set("leshua_refund_id", "channel-refund-1"));
        PayChannelHandler handler = "wx".equals(platform) ? wxHandler() : aliHandler();

        handler.refund(payOrder(), "1.00");

        String expectedStatus = switch (expected) {
            case "pending" -> PayOrderRefundStatusEnum.REFUND_PENDING.getValue();
            case "success" -> PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue();
            default -> PayOrderRefundStatusEnum.REFUND_FAIL.getValue();
        };
        verify(refundService).updateChannelResult(anyString(), eq("channel-refund-1"),
                anyString(), eq(expectedStatus), any(Date.class));
    }

    private LeshuaWxPayChannelHandler wxHandler() {
        LeshuaWxPayChannelHandler handler = new LeshuaWxPayChannelHandler();
        inject(handler);
        return handler;
    }

    private LeshuaAliPayChannelHandler aliHandler() {
        LeshuaAliPayChannelHandler handler = new LeshuaAliPayChannelHandler();
        inject(handler);
        return handler;
    }

    private void inject(Object handler) {
        ReflectionTestUtils.setField(handler, "routingService", routingService);
        ReflectionTestUtils.setField(handler, "leshuaPayClient", client);
        ReflectionTestUtils.setField(handler, "payRefundApplyHelper", refundHelper);
    }

    private String signedBody(String status) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("status", status);
        values.put("third_order", "order-1");
        values.put("pre_order", "pay-channel-1");
        values.put("amount", "100");
        JSONObject body = JSONUtil.parseObj(values);
        body.set("sign", PayMd5SignUtils.generateSign(values, KEY));
        return body.toString();
    }

    private PayOrder payOrder() {
        PayOrder order = new PayOrder();
        order.setOutTradeNo("order-1");
        order.setThirdTradeNo("pay-channel-1");
        order.setMerchantId("merchant-1");
        return order;
    }
}
