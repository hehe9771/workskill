/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.dashboard.result.FinancePoolItemResult;
import vip.ql.finance.modular.dashboard.result.FinanceRiskAlertView;

import java.math.BigDecimal;
import java.util.List;

/**
 * 经营驾驶舱汇总结果
 **/
@Getter
@Setter
public class BizDashboardSummaryResult {

    @Schema(description = "今日 GMV")
    private BigDecimal todayOrderAmount;

    @Schema(description = "今日订单数")
    private Long todayOrderCount;

    @Schema(description = "较昨日 GMV 变化(%)")
    private BigDecimal todayAmountChangePercent;

    @Schema(description = "本月 GMV")
    private BigDecimal monthOrderAmount;

    @Schema(description = "本月订单数")
    private Long monthOrderCount;

    @Schema(description = "注册会员总数")
    private Long totalMemberCount;

    @Schema(description = "今日新增会员")
    private Long todayNewMemberCount;

    @Schema(description = "待发货订单数")
    private Long waitShipCount;

    @Schema(description = "待审核提现笔数")
    private Long pendingCashCount;

    @Schema(description = "待审核提现金额")
    private BigDecimal pendingCashAmount;

    @Schema(description = "待入账金额")
    private BigDecimal pendingRevenueAmount;

    @Schema(description = "待入账笔数")
    private Long pendingRevenueCount;

    @Schema(description = "近30天复购率(%)")
    private BigDecimal repurchaseRate;

    @Schema(description = "业务收入（业务管理实收金额累计）")
    private BigDecimal businessIncomeAmount;

    @Schema(description = "业务角色人数（参与实收汇总）")
    private Long businessRoleCount;

    @Schema(description = "平台总资金")
    private BigDecimal totalFund;

    @Schema(description = "资金池")
    private List<FinancePoolItemResult> pools;

    @Schema(description = "经营趋势")
    private BizDashboardTrendResult trend;

    @Schema(description = "待办事项")
    private List<BizDashboardTodoItemResult> todos;

    @Schema(description = "角色分润概览")
    private List<BizDashboardRoleRevenueItemResult> roleRevenues;

    @Schema(description = "最新订单")
    private List<BizDashboardRecentOrderItemResult> recentOrders;

    @Schema(description = "风险预警")
    private List<FinanceRiskAlertView> alerts;
}
