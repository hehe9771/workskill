/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.listener;

import jakarta.annotation.Resource;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import vip.ql.order.api.OrderApi;
import vip.ql.pay.api.event.PaySuccessEvent;

/**
 * 支付成功事件：跨服务通知 ql-order-app 更新商城订单。
 * 显式排序：order 通知先于 biz 通知（{@code PaySuccessBizNotifyListener}），避免监听器顺序不定。
 *
 * @author lyq
 */
@Component
public class PaySuccessOrderNotifyListener {

    /** 支付成功监听顺序：order 通知 */
    public static final int ORDER = 100;

    @Resource
    private OrderApi orderApi;

    @Order(ORDER)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onPaySuccess(PaySuccessEvent event) {
        if (event == null || event.isInternalSync()) {
            return;
        }
        orderApi.onPaySuccessByOutTradeNo(event.getOutTradeNo(), event.getPayTime());
    }
}
