package vip.ql.pay.modular.order.listener;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.order.api.OrderApi;
import vip.ql.pay.api.event.PaySuccessEvent;
import java.util.Date;
import static org.mockito.Mockito.*;

class PaySuccessOrderNotifyListenerTest {

    @Test
    void internalSyncDoesNotCallOrderApi() {
        OrderApi orderApi = mock(OrderApi.class);
        PaySuccessOrderNotifyListener listener = new PaySuccessOrderNotifyListener();
        ReflectionTestUtils.setField(listener, "orderApi", orderApi);
        listener.onPaySuccess(new PaySuccessEvent(this, "NO-1", "T1", "15.00", "BALANCE", new Date(), true));
        verify(orderApi, never()).onPaySuccessByOutTradeNo(any(), any());
    }

    @Test
    void channelNotifyStillCallsOrderApi() {
        OrderApi orderApi = mock(OrderApi.class);
        PaySuccessOrderNotifyListener listener = new PaySuccessOrderNotifyListener();
        ReflectionTestUtils.setField(listener, "orderApi", orderApi);
        Date payTime = new Date();
        listener.onPaySuccess(new PaySuccessEvent(this, "NO-1", "T1", "15.00", "WXPAY", payTime, false));
        verify(orderApi).onPaySuccessByOutTradeNo("NO-1", payTime);
    }
}
