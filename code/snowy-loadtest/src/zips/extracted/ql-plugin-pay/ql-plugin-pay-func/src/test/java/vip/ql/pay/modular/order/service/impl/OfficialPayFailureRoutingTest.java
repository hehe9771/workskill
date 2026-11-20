/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service.impl;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.modular.ali.service.impl.PayAliServiceImpl;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.wx.service.impl.PayWxServiceImpl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OfficialPayFailureRoutingTest {

    @Test
    void aliClosedStatusRoutesThroughApplyPayNotify() {
        PayOrderService payOrderService = mock(PayOrderService.class);
        when(payOrderService.applyPayNotify(any())).thenReturn(true);
        PayAliServiceImpl service = new PayAliServiceImpl();
        ReflectionTestUtils.setField(service, "payOrderService", payOrderService);
        PayOrder order = pendingOrder();

        ReflectionTestUtils.invokeMethod(service, "updateOrderInfo", order, "TRADE_CLOSED",
                "ALI-1", "10.00", "buyer-1", null, null);

        PayChannelNotifyResult notify = captureNotify(payOrderService);
        assertFalse(notify.isSuccess());
        assertEquals("TRADE_CLOSED", notify.getPayStatus());
        verify(payOrderService, never()).updateById(any(PayOrder.class));
    }

    @Test
    void wxPayErrorStatusRoutesThroughApplyPayNotify() {
        PayOrderService payOrderService = mock(PayOrderService.class);
        when(payOrderService.applyPayNotify(any())).thenReturn(true);
        PayWxServiceImpl service = new PayWxServiceImpl();
        ReflectionTestUtils.setField(service, "payOrderService", payOrderService);
        PayOrder order = pendingOrder();

        ReflectionTestUtils.invokeMethod(service, "updateOrderInfo", order, "PAYERROR",
                "WX-1", "10.00", "openid-1", null, null);

        PayChannelNotifyResult notify = captureNotify(payOrderService);
        assertFalse(notify.isSuccess());
        assertEquals("PAYERROR", notify.getPayStatus());
        verify(payOrderService, never()).updateById(any(PayOrder.class));
    }

    private static PayChannelNotifyResult captureNotify(PayOrderService payOrderService) {
        ArgumentCaptor<PayChannelNotifyResult> captor = ArgumentCaptor.forClass(PayChannelNotifyResult.class);
        verify(payOrderService).applyPayNotify(captor.capture());
        return captor.getValue();
    }

    private static PayOrder pendingOrder() {
        PayOrder order = new PayOrder();
        order.setId(1L);
        order.setOutTradeNo("OT-1");
        order.setMerchantId("mch-1");
        return order;
    }
}
