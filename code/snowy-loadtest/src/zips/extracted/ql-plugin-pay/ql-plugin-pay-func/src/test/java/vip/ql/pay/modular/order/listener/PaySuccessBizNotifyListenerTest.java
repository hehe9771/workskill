/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.listener;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.modular.investment.api.BizAgentApplyApi;
import vip.ql.pay.api.event.PaySuccessEvent;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class PaySuccessBizNotifyListenerTest {

    @Test
    void internalSyncDoesNotCallBiz() {
        BizAgentApplyApi api = mock(BizAgentApplyApi.class);
        PaySuccessBizNotifyListener listener = new PaySuccessBizNotifyListener();
        ReflectionTestUtils.setField(listener, "bizAgentApplyApi", api);
        listener.onPaySuccess(new PaySuccessEvent(this, "AGENT_DEP_1", "T1", "1.00", "BALANCE", new Date(), true));
        verify(api, never()).onDepositPaySuccess(anyString(), anyString(), anyString(), any());
    }

    @Test
    void nonAgentOutTradeNoDoesNotCallBiz() {
        BizAgentApplyApi api = mock(BizAgentApplyApi.class);
        PaySuccessBizNotifyListener listener = new PaySuccessBizNotifyListener();
        ReflectionTestUtils.setField(listener, "bizAgentApplyApi", api);
        listener.onPaySuccess(new PaySuccessEvent(this, "NO-1", "T1", "1.00", "WXPAY", new Date(), false));
        verify(api, never()).onDepositPaySuccess(anyString(), anyString(), anyString(), any());
    }

    @Test
    void agentChannelNotifyCallsBiz() {
        BizAgentApplyApi api = mock(BizAgentApplyApi.class);
        PaySuccessBizNotifyListener listener = new PaySuccessBizNotifyListener();
        ReflectionTestUtils.setField(listener, "bizAgentApplyApi", api);
        Date payTime = new Date();
        listener.onPaySuccess(new PaySuccessEvent(this, "AGENT_DEP_1", "T1", "20000.00", "WXPAY", payTime, false));
        verify(api).onDepositPaySuccess("AGENT_DEP_1", "WXPAY", "20000.00", payTime);
    }

    @Test
    void servicerFeeChannelNotifyCallsBiz() {
        BizAgentApplyApi api = mock(BizAgentApplyApi.class);
        PaySuccessBizNotifyListener listener = new PaySuccessBizNotifyListener();
        ReflectionTestUtils.setField(listener, "bizAgentApplyApi", api);
        Date payTime = new Date();
        listener.onPaySuccess(new PaySuccessEvent(this, "SERVICER_FEE_9", "T1", "24800.00", "WXPAY", payTime, false));
        verify(api).onServicerFeePaySuccess("SERVICER_FEE_9", "WXPAY", "24800.00", payTime);
        verify(api, never()).onDepositPaySuccess(anyString(), anyString(), anyString(), any());
    }
}
