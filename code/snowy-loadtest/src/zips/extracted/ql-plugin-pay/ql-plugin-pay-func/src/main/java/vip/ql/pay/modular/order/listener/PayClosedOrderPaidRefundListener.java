/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.listener;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import vip.ql.pay.api.event.PayClosedOrderPaidEvent;
import vip.ql.pay.modular.order.service.PayOrderService;

/**
 * 关单后到账：原路退回。
 * 放在事务提交后调通道，退款失败只告警，回调已经应答成功，留痕字段不能跟着回滚。
 *
 * @author lyq
 */
@Slf4j
@Component
public class PayClosedOrderPaidRefundListener {

    @Resource
    private PayOrderService payOrderService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onClosedOrderPaid(PayClosedOrderPaidEvent event) {
        if (event == null) {
            return;
        }
        try {
            payOrderService.refundClosedOrderPayment(event.getOutTradeNo(), event.getPayAmount());
        } catch (RuntimeException ex) {
            log.error("关单后到账退款失败，需人工跟进 outTradeNo={} tradeNo={} payAmount={} msg={}",
                    event.getOutTradeNo(), event.getTradeNo(), event.getPayAmount(), ex.getMessage());
        }
    }
}
