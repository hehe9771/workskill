/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.support;

import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.degrade.QlDegradeProperties;
import vip.ql.finance.modular.dashboard.result.FinanceDashboardSummaryResult;
import vip.ql.finance.modular.dashboard.result.FinanceTrendResult;
import vip.ql.finance.modular.dashboard.service.FinanceDashboardService;
import vip.ql.finance.modular.stats.service.FinanceStatsService;

/**
 * 财务驾驶舱汇总/趋势快照（定时预计算写入 Redis + stats，供读路径降级）
 *
 * @author lyq
 */
@Slf4j
@Component
public class FinanceDashboardSnapshotSupport {

    public static final String SNAPSHOT_KEY = "finance:dashboard:summary:snapshot";
    public static final String TREND_SNAPSHOT_KEY = "finance:dashboard:trend:snapshot";

    private static final String STATS_SUMMARY = "DASHBOARD_SUMMARY";
    private static final String STATS_TREND = "DASHBOARD_TREND";

    @Resource
    private FinanceDashboardService financeDashboardService;

    @Resource
    private CommonCacheOperator commonCacheOperator;

    @Resource
    private QlDegradeProperties degradeProperties;

    @Resource
    private FinanceStatsService financeStatsService;

    @Scheduled(cron = "${ql.degrade.dashboard-snapshot-cron:0 5 * * * ?}")
    public void refreshSnapshot() {
        long ttl = Math.max(300, degradeProperties.getDashboardSnapshotTtlSeconds());
        refreshSummarySnapshot(ttl);
        refreshTrendSnapshot(ttl);
    }

    private void refreshSummarySnapshot(long ttl) {
        try {
            refreshSummarySnapshot(ttl, financeDashboardService.summaryLive());
        } catch (Exception ex) {
            log.warn("财务驾驶舱汇总快照刷新失败: {}", ex.getMessage());
        }
    }

    private void refreshTrendSnapshot(long ttl) {
        try {
            refreshTrendSnapshot(ttl, financeDashboardService.trendLive());
        } catch (Exception ex) {
            log.warn("财务驾驶舱趋势快照刷新失败: {}", ex.getMessage());
        }
    }

    public FinanceDashboardSummaryResult readSnapshotIfPresent() {
        Object raw = commonCacheOperator.get(SNAPSHOT_KEY);
        if (raw == null) {
            return null;
        }
        return JSONUtil.toBean(String.valueOf(raw), FinanceDashboardSummaryResult.class);
    }

    public FinanceTrendResult readTrendSnapshotIfPresent() {
        Object raw = commonCacheOperator.get(TREND_SNAPSHOT_KEY);
        if (raw == null) {
            return null;
        }
        return JSONUtil.toBean(String.valueOf(raw), FinanceTrendResult.class);
    }

    /** 读路径：Redis → finance_stats 最近一次（可过期）。 */
    public FinanceDashboardSummaryResult readSummaryCacheOrStale() {
        FinanceDashboardSummaryResult snap = readSnapshotIfPresent();
        if (snap != null) {
            return snap;
        }
        return parseSummary(financeStatsService.getLatestPayload(STATS_SUMMARY));
    }

    /** 读路径：Redis → finance_stats 最近一次（可过期）。 */
    public FinanceTrendResult readTrendCacheOrStale() {
        FinanceTrendResult snap = readTrendSnapshotIfPresent();
        if (snap != null) {
            return snap;
        }
        return parseTrend(financeStatsService.getLatestPayload(STATS_TREND));
    }

    /** 请求路径 live 成功后回写，保证下次优先命中 Redis。 */
    public void writeSummarySnapshot(FinanceDashboardSummaryResult summary) {
        if (summary == null) {
            return;
        }
        long ttl = Math.max(300, degradeProperties.getDashboardSnapshotTtlSeconds());
        refreshSummarySnapshot(ttl, summary);
    }

    public void writeTrendSnapshot(FinanceTrendResult trend) {
        if (trend == null) {
            return;
        }
        long ttl = Math.max(300, degradeProperties.getDashboardSnapshotTtlSeconds());
        refreshTrendSnapshot(ttl, trend);
    }

    private void refreshSummarySnapshot(long ttl, FinanceDashboardSummaryResult summary) {
        String payload = JSONUtil.toJsonStr(summary);
        financeStatsService.savePayload(STATS_SUMMARY, payload, ttl, "财务驾驶舱汇总快照");
        commonCacheOperator.put(SNAPSHOT_KEY, payload, ttl);
    }

    private void refreshTrendSnapshot(long ttl, FinanceTrendResult trend) {
        String payload = JSONUtil.toJsonStr(trend);
        financeStatsService.savePayload(STATS_TREND, payload, ttl, "财务驾驶舱趋势快照");
        commonCacheOperator.put(TREND_SNAPSHOT_KEY, payload, ttl);
    }

    private static FinanceDashboardSummaryResult parseSummary(String payload) {
        if (payload == null || payload.isBlank()) {
            return null;
        }
        try {
            return JSONUtil.toBean(payload, FinanceDashboardSummaryResult.class);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static FinanceTrendResult parseTrend(String payload) {
        if (payload == null || payload.isBlank()) {
            return null;
        }
        try {
            return JSONUtil.toBean(payload, FinanceTrendResult.class);
        } catch (Exception ignored) {
            return null;
        }
    }
}
