/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务驾驶舱汇总出参
 */
@Getter
@Setter
public class FinanceDashboardSummaryResult {

    @Schema(description = "平台总资金")
    private BigDecimal totalFund;

    @Schema(description = "资金池")
    private List<FinancePoolItemResult> pools;

    @Schema(description = "待审核提现笔数")
    private Long pendingCashCount;

    @Schema(description = "待审核提现金额")
    private BigDecimal pendingCashAmount;

    @Schema(description = "本月提现金额")
    private BigDecimal monthWithdrawAmount;

    @Schema(description = "本月红包金额")
    private BigDecimal redPacketMonthAmount;

    @Schema(description = "本月红包笔数")
    private Long redPacketMonthCount;

    @Schema(description = "待入账金额")
    private BigDecimal pendingRevenueAmount;

    @Schema(description = "提现率(%)")
    private BigDecimal withdrawRate;

    @Schema(description = "月均增长率(%)")
    private BigDecimal monthGrowthRate;

    @Schema(description = "预警列表")
    private List<FinanceRiskAlertView> alerts;
}
