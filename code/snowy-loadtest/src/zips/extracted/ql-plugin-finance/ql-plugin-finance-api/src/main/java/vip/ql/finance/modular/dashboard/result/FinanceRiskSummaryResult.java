/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 财务风控汇总出参
 */
@Getter
@Setter
public class FinanceRiskSummaryResult {
	private Long totalCount;
	private Long processingCount;
	private Long handledCount;

    @Schema(description = "待处理预警")
    private Long pendingCount;

    @Schema(description = "高风险")
    private Long highCount;

    @Schema(description = "黑名单数量")
    private Long blacklistCount;

    @Schema(description = "今日新增黑名单")
    private Long todayBlacklistCount;

    @Schema(description = "预警列表")
    private List<FinanceRiskAlertView> alerts;
}
