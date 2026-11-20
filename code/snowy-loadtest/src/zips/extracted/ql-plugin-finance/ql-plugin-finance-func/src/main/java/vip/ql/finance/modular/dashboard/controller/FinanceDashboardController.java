/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.dashboard.param.FinanceFundDrillQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceFundPoolIeQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpenseDetailParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpensePayMethodQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpenseQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceRedPacketOrderPageParam;
import vip.ql.finance.modular.dashboard.result.*;
import vip.ql.finance.modular.dashboard.service.FinanceDashboardService;
import vip.ql.finance.modular.fundpoolday.param.FinanceFundPoolDayStatRunParam;
import vip.ql.finance.modular.fundpoolday.service.FinanceFundPoolDayStatService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 财务驾驶舱B端控制器
 *
 * @author lyq
 */
@Tag(name = "财务驾驶舱B端控制器")
@RestController
@Validated
public class FinanceDashboardController {

    @Resource
    private FinanceDashboardService financeDashboardService;

    @Resource
    private FinanceFundPoolDayStatService financeFundPoolDayStatService;

    @Operation(summary = "驾驶舱汇总")
    @SaCheckPermission("/finance/dashboard/summary")
    @GetMapping("/finance/dashboard/summary")
    public CommonResult<FinanceDashboardSummaryResult> summary() {
        return CommonResult.data(financeDashboardService.summary());
    }

    @Operation(summary = "资金趋势")
    @SaCheckPermission("/finance/dashboard/trend")
    @GetMapping("/finance/dashboard/trend")
    public CommonResult<FinanceTrendResult> trend() {
        return CommonResult.data(financeDashboardService.trend());
    }

    @Operation(summary = "资金结构下钻（角色分布）")
    @SaCheckPermission("/finance/dashboard/fundDrill")
    @GetMapping("/finance/dashboard/fundDrill")
    public CommonResult<FinanceFundDrillResult> fundDrill(@RequestParam String poolType) {
        return CommonResult.data(financeDashboardService.fundDrill(poolType));
    }

    @Operation(summary = "资金结构下钻（人员明细）")
    @SaCheckPermission("/finance/dashboard/fundDrillUsers")
    @GetMapping("/finance/dashboard/fundDrillUsers")
    public CommonResult<List<FinanceFundDrillUserResult>> fundDrillUsers(FinanceFundDrillQueryParam param) {
        return CommonResult.data(financeDashboardService.fundDrillUsers(param));
    }

    @Operation(summary = "资金结构下钻（业务明细）")
    @SaCheckPermission("/finance/dashboard/fundDrillOrders")
    @GetMapping("/finance/dashboard/fundDrillOrders")
    public CommonResult<List<FinanceFundDrillOrderResult>> fundDrillOrders(FinanceFundDrillQueryParam param) {
        return CommonResult.data(financeDashboardService.fundDrillOrders(param));
    }

    @Operation(summary = "收支汇总")
    @SaCheckPermission("/finance/incomeExpense/summary")
    @GetMapping("/finance/incomeExpense/summary")
    public CommonResult<FinanceIncomeExpenseSummaryResult> incomeExpenseSummary(FinanceIncomeExpenseQueryParam queryParam) {
        return CommonResult.data(financeDashboardService.incomeExpenseSummary(queryParam));
    }

    @Operation(summary = "收支明细查询")
    @SaCheckPermission("/finance/incomeExpense/detail")
    @GetMapping("/finance/incomeExpense/detail")
    public CommonResult<Page<FinanceIncomeExpenseDetailResult>> incomeExpenseDetail(FinanceIncomeExpenseDetailParam detailParam) {
        return CommonResult.data(financeDashboardService.incomeExpenseDetail(detailParam));
    }

    @Operation(summary = "平台收入收款方式汇总（全口径，支持单日与周期区间）")
    @SaCheckPermission("/finance/incomeExpense/summary")
    @GetMapping("/finance/incomeExpense/payMethodSummary")
    public CommonResult<FinanceIncomeExpensePayMethodSummaryResult> incomeExpensePayMethodSummary(FinanceIncomeExpensePayMethodQueryParam param) {
        return CommonResult.data(financeDashboardService.incomeExpensePayMethodSummary(param));
    }

    @Operation(summary = "资金池收支分类汇总")
    @SaCheckPermission("/finance/dashboard/fundPoolIeSummary")
    @GetMapping("/finance/dashboard/fundPoolIeSummary")
    public CommonResult<FinanceFundPoolIeSummaryResult> fundPoolIeSummary(FinanceFundPoolIeQueryParam param) {
        return CommonResult.data(financeDashboardService.fundPoolIeSummary(param));
    }

    @Operation(summary = "资金池收支交易明细")
    @SaCheckPermission("/finance/dashboard/fundPoolIeDetail")
    @GetMapping("/finance/dashboard/fundPoolIeDetail")
    public CommonResult<Page<FinanceFundPoolIeDetailResult>> fundPoolIeDetail(FinanceFundPoolIeQueryParam param) {
        return CommonResult.data(financeDashboardService.fundPoolIeDetail(param));
    }

    @Operation(summary = "资金池收支按天列表")
    @SaCheckPermission("/finance/dashboard/fundPoolIeDaily")
    @GetMapping("/finance/dashboard/fundPoolIeDaily")
    public CommonResult<List<FinanceFundPoolIeDailyResult>> fundPoolIeDaily(FinanceFundPoolIeQueryParam param) {
        return CommonResult.data(financeDashboardService.fundPoolIeDaily(param));
    }

    @Operation(summary = "资金池日汇总补跑")
    @CommonLog("资金池日汇总补跑")
    @SaCheckPermission("/finance/dashboard/fundPoolDayStat/run")
    @PostMapping("/finance/dashboard/fundPoolDayStat/run")
    public CommonResult<Integer> fundPoolDayStatRun(@RequestBody FinanceFundPoolDayStatRunParam param) {
        if (param != null && StrUtil.isNotBlank(param.getStatDate())) {
            LocalDate statDate = parseRunDate(param.getStatDate(), "statDate");
            financeFundPoolDayStatService.runDaily(statDate);
            return CommonResult.data(1);
        }
        if (param != null && StrUtil.isNotBlank(param.getFromDate()) && StrUtil.isNotBlank(param.getToDate())) {
            LocalDate from = parseRunDate(param.getFromDate(), "fromDate");
            LocalDate to = parseRunDate(param.getToDate(), "toDate");
            if (from.isAfter(to)) {
                throw new CommonException("fromDate不能晚于toDate");
            }
            if (ChronoUnit.DAYS.between(from, to) + 1 > 90) {
                throw new CommonException("回填区间不能超过90天");
            }
            return CommonResult.data(financeFundPoolDayStatService.backfill(from, to));
        }
        throw new CommonException("请指定 statDate 或 fromDate+toDate");
    }

    private static LocalDate parseRunDate(String value, String field) {
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new CommonException(field + "格式无效，应为 yyyy-MM-dd");
        }
    }

    @Operation(summary = "对账汇总")
    @SaCheckPermission("/finance/reconciliation/summary")
    @GetMapping("/finance/reconciliation/summary")
    public CommonResult<FinanceReconciliationSummaryResult> reconciliationSummary() {
        return CommonResult.data(financeDashboardService.reconciliationSummary());
    }

    @Operation(summary = "报表列表")
    @SaCheckPermission("/finance/report/list")
    @GetMapping("/finance/report/list")
    public CommonResult<List<FinanceReportItemResult>> reportList() {
        return CommonResult.data(financeDashboardService.reportList());
    }

    @Operation(summary = "红包汇总")
    @SaCheckPermission("/finance/redPacket/summary")
    @GetMapping("/finance/redPacket/summary")
    public CommonResult<FinanceRedPacketSummaryResult> redPacketSummary() {
        return CommonResult.data(financeDashboardService.redPacketSummary());
    }

    @Operation(summary = "风控汇总")
    @SaCheckPermission("/finance/risk/summary")
    @GetMapping("/finance/risk/summary")
    public CommonResult<FinanceRiskSummaryResult> riskSummary() {
        return CommonResult.data(financeDashboardService.riskSummary());
    }

    @Operation(summary = "红包签到包分页")
    @SaCheckPermission("/finance/redPacket/orderPage")
    @GetMapping("/finance/redPacket/orderPage")
    public CommonResult<Page<FinanceRedPacketOrderView>> redPacketOrderPage(FinanceRedPacketOrderPageParam pageParam) {
        return CommonResult.data(financeDashboardService.redPacketOrderPage(pageParam));
    }
}
