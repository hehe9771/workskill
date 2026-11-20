/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.math.BigDecimal;

/**
 * 财务Reconciliation汇总出参
 */
@Getter
@Setter
public class FinanceReconciliationSummaryResult {

    @Schema(description = "今日是否平衡")
    private Boolean todayBalanced;
	private BigDecimal todayDiffAmount;
	private Boolean yesterdayBalanced;
	private BigDecimal yesterdayDiffAmount;
	private Long monthAbnormalCount;
	private Long monthHandledCount;

    @Schema(description = "近7日差异笔数")
    private Long recentDiffCount;

    @Schema(description = "待处理差异笔数")
    private Long pendingDiffCount;

    @Schema(description = "日终对账记录")
    private List<FinanceReconciliationDayResult> days;
}
