/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.fundpoolday.config;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.finance.modular.fundpoolday.service.FinanceFundPoolDayStatService;

import java.time.LocalDate;

/**
 * 财务资金资金池日统计Scheduler
 *
 * @author lyq
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ql.finance.fund-pool-day-stat.scheduled.enabled", havingValue = "true", matchIfMissing = true)
public class FinanceFundPoolDayStatScheduler {

    @Resource
    private FinanceFundPoolDayStatService financeFundPoolDayStatService;

    @Scheduled(cron = "${ql.finance.fund-pool-day-stat.cron:0 0 1 * * ?}")
    public void runYesterday() {
        LocalDate day = LocalDate.now().minusDays(1);
        try {
            financeFundPoolDayStatService.runDaily(day);
        } catch (Exception e) {
            log.error("资金池日汇总失败 statDate={}", day, e);
        }
    }

    /**
     * 每天凌晨自动检查最近 40 天的汇总缺口并回填（逐日串行计算约 15-25 分钟，安排在夜间低峰）。
     * 部署/中断后的历史缺口由此补齐，避免资金池接口逐日 live 降级导致超时。
     */
    @Scheduled(cron = "${ql.finance.fund-pool-day-stat.backfill-cron:0 10 1 * * ?}")
    public void fillMissingDays() {
        LocalDate end = LocalDate.now().minusDays(1);
        LocalDate start = end.minusDays(39);
        try {
            int filled = financeFundPoolDayStatService.backfill(start, end);
            if (filled > 0) {
                log.info("资金池日汇总缺口回填完成 {} 天 ({} ~ {})", filled, start, end);
            }
        } catch (Exception e) {
            log.error("资金池日汇总缺口回填失败 ({} ~ {})", start, end, e);
        }
    }
}
