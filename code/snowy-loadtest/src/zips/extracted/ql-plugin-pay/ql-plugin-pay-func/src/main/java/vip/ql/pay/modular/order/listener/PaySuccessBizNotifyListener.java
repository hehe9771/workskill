/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.listener;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;
import vip.ql.biz.modular.investment.api.BizAgentApplyApi;
import vip.ql.pay.api.event.PaySuccessEvent;

/**
 * 支付成功事件：代理订金（AGENT_DEP_ 前缀）跨服务通知 ql-biz-app。
 * 显式排序：排在 {@link PaySuccessOrderNotifyListener} 之后，让两个监听器顺序确定。
 *
 * @author lyq
 */
@Component
@ConditionalOnMissingBean(name = "bizAgentApplyApiProvider")
public class PaySuccessBizNotifyListener {

    /** 支付成功监听顺序：biz 通知，晚于 order 通知 */
    public static final int ORDER = PaySuccessOrderNotifyListener.ORDER + 10;

    private static final String AGENT_PREFIX = "AGENT_DEP_";

    @Resource
    private BizAgentApplyApi bizAgentApplyApi;

    @Order(ORDER)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onPaySuccess(PaySuccessEvent event) {
        if (event == null || event.isInternalSync() || StrUtil.isBlank(event.getOutTradeNo())) {
            return;
        }
        if (event.getOutTradeNo().startsWith(AGENT_PREFIX)) {
            bizAgentApplyApi.onDepositPaySuccess(event.getOutTradeNo(), event.getPayPlatform(),
                    event.getPayAmount(), event.getPayTime());
            return;
        }
        if (event.getOutTradeNo().startsWith(BizAgentApplyApi.SERVICER_FEE_PREFIX)) {
            bizAgentApplyApi.onServicerFeePaySuccess(event.getOutTradeNo(), event.getPayPlatform(),
                    event.getPayAmount(), event.getPayTime());
        }
    }
}
