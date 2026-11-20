/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.config;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendMonthlyRunParam;
import vip.ql.finance.modular.dividendpool.service.DividendMonthlyDistributionService;

import java.util.List;

/**
 * DividendMonthlyDistributionScheduler
 *
 * @author lyq
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ql.dividend.scheduled.enabled", havingValue = "true", matchIfMissing = true)
public class DividendMonthlyDistributionScheduler {

    @Resource
    private DividendMonthlyDistributionService monthlyDistributionService;

    /** 每月1日 01:30 结算上月股东/联创加权分红 */
    @Scheduled(cron = "${ql.dividend.monthly.cron:0 30 1 1 * ?}")
    public void runMonthlyDistribution() {
        for (String poolType : List.of("shareholder", "cofounder")) {
            runSafe(poolType);
        }
    }

    private void runSafe(String poolType) {
        try {
            FinanceDividendMonthlyRunParam param = new FinanceDividendMonthlyRunParam();
            param.setPoolType(poolType);
            monthlyDistributionService.runMonthly(param);
        } catch (Exception e) {
            log.error("月度分红发放任务失败 poolType={}", poolType, e);
        }
    }
}
