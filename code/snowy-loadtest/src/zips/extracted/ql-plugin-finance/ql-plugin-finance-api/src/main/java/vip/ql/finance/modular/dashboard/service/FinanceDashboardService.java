/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.finance.modular.dashboard.param.FinanceFundDrillQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceFundPoolIeQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpenseDetailParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpensePayMethodQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpenseQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceRedPacketOrderPageParam;
import vip.ql.finance.modular.dashboard.result.*;

import java.util.List;

/**
 * 财务驾驶舱服务
 *
 * @author lyq
 */
public interface FinanceDashboardService {

    FinanceDashboardSummaryResult summary();

    /** 实时聚合（供快照任务使用，不做读降级） */
    FinanceDashboardSummaryResult summaryLive();

    FinanceFundDrillResult fundDrill(String poolType);

    List<FinanceFundDrillUserResult> fundDrillUsers(FinanceFundDrillQueryParam param);

    List<FinanceFundDrillOrderResult> fundDrillOrders(FinanceFundDrillQueryParam param);

    FinanceTrendResult trend();

    /** 实时聚合（供快照任务使用，不做读降级） */
    FinanceTrendResult trendLive();

    FinanceIncomeExpenseSummaryResult incomeExpenseSummary(FinanceIncomeExpenseQueryParam queryParam);

    Page<FinanceIncomeExpenseDetailResult> incomeExpenseDetail(FinanceIncomeExpenseDetailParam param);

    /** 单日平台收入支付方式构成（仅现金类） */
    FinanceIncomeExpensePayMethodSummaryResult incomeExpensePayMethodSummary(FinanceIncomeExpensePayMethodQueryParam param);

    FinanceFundPoolIeSummaryResult fundPoolIeSummary(FinanceFundPoolIeQueryParam param);

    /** 实时聚合（供日结任务与混合读降级；不读 day_stat） */
    FinanceFundPoolIeSummaryResult fundPoolIeSummaryLive(FinanceFundPoolIeQueryParam param);

    List<FinanceFundPoolIeDailyResult> fundPoolIeDaily(FinanceFundPoolIeQueryParam param);

    Page<FinanceFundPoolIeDetailResult> fundPoolIeDetail(FinanceFundPoolIeQueryParam param);

    /**
     * 日结专用：构建分类明细（仅 category/flowType 等聚合字段），不做用户名/CID 补全，避免大 IN 查询拖垮日结。
     */
    List<FinanceFundPoolIeDetailResult> fundPoolIeDetailsForDayStat(FinanceFundPoolIeQueryParam param);

    FinanceReconciliationSummaryResult reconciliationSummary();

    List<FinanceReportItemResult> reportList();

    FinanceRedPacketSummaryResult redPacketSummary();

    FinanceRiskSummaryResult riskSummary();

    Page<FinanceRedPacketOrderView> redPacketOrderPage(FinanceRedPacketOrderPageParam pageParam);
}
