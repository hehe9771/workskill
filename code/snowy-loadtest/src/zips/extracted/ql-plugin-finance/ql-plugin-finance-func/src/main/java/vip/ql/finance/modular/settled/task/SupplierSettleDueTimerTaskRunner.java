/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.task;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.common.timer.CommonTimerTaskRunner;
import vip.ql.finance.modular.settled.service.FinanceOrderSettledService;

/**
 * 供应商账期到期结算定时任务
 *
 * <p>扫描 PENDING 且 settleAt&lt;=now 的结算快照，逐单独立事务结算并写供应商收入流水。
 * 在后台「运维 → 系统运维 → 任务调度」中新增任务并选择本类，配置 cron 即可调度。</p>
 *
 * @author lyq
 */
@Slf4j
@Component
public class SupplierSettleDueTimerTaskRunner implements CommonTimerTaskRunner {

    @Resource
    private FinanceOrderSettledService financeOrderSettledService;

    @Override
    public void action(String extJson) {
        FinanceOrderSettledService.SettleDueResult result = financeOrderSettledService.settleDue();
        log.info("供应商账期到期结算执行完成，待结算总数={}，成功={}，失败={}，结算金额={}",
                result.getTotal(), result.getSuccessCount(), result.getErrorCount(), result.getSettledSupplierMoney());
    }
}
