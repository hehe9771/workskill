/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendDistributionConfirmParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendDistributionPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendMonthlyRunParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPerfMonthlyPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolIncomeLedgerPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolIncomePageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolTransferPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolTransferParam;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendDistributionView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendMonthlyRunResult;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolIncomeLedgerView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolIncomeView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolSummaryResult;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolTransferView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolView;
import vip.ql.finance.modular.dividendpool.service.DividendMonthlyDistributionService;
import vip.ql.finance.modular.dividendpool.service.FinanceDividendPoolService;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPerfMonthly;

import java.io.IOException;

/**
 * 资金池管理B端控制器
 * @author lyq
 */
@Tag(name = "资金池管理B端控制器")
@RestController
@Validated
public class FinanceDividendPoolController {

    @Resource
    private FinanceDividendPoolService financeDividendPoolService;
    @Resource
    private DividendMonthlyDistributionService monthlyDistributionService;

    @Operation(summary = "资金池统计")
    @SaCheckPermission("/finance/dividendPool/summary")
    @GetMapping("/finance/dividendPool/summary")
    public CommonResult<FinanceDividendPoolSummaryResult> summary() {
        return CommonResult.data(financeDividendPoolService.summary());
    }

    @Operation(summary = "资金池列表")
    @SaCheckPermission("/finance/dividendPool/poolPage")
    @GetMapping("/finance/dividendPool/poolPage")
    public CommonResult<Page<FinanceDividendPoolView>> poolPage(FinanceDividendPoolPageParam pageParam) {
        return CommonResult.data(financeDividendPoolService.poolPage(pageParam));
    }

    @Operation(summary = "导出分红资金池")
    @CommonLog("导出分红资金池")
    @SaCheckPermission("/finance/dividendPool/poolExport")
    @PostMapping(value = "/finance/dividendPool/poolExport", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void poolExport(@RequestBody FinanceDividendPoolPageParam pageParam, HttpServletResponse response) throws IOException {
        financeDividendPoolService.poolExport(pageParam, response);
    }

    @Operation(summary = "订单入账月度汇总分页")
    @SaCheckPermission("/finance/dividendPool/incomePage")
    @GetMapping("/finance/dividendPool/incomePage")
    public CommonResult<Page<FinanceDividendPoolIncomeView>> incomePage(FinanceDividendPoolIncomePageParam pageParam) {
        return CommonResult.data(financeDividendPoolService.incomePage(pageParam));
    }

    @Operation(summary = "导出订单入账月度汇总")
    @CommonLog("导出订单入账月度汇总")
    @SaCheckPermission("/finance/dividendPool/incomeExport")
    @PostMapping(value = "/finance/dividendPool/incomeExport", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void incomeExport(@RequestBody FinanceDividendPoolIncomePageParam pageParam, HttpServletResponse response) throws IOException {
        financeDividendPoolService.incomeExport(pageParam, response);
    }

    @Operation(summary = "入账流水分页")
    @SaCheckPermission("/finance/dividendPool/incomeLedgerPage")
    @GetMapping("/finance/dividendPool/incomeLedgerPage")
    public CommonResult<Page<FinanceDividendPoolIncomeLedgerView>> incomeLedgerPage(FinanceDividendPoolIncomeLedgerPageParam pageParam) {
        return CommonResult.data(financeDividendPoolService.incomeLedgerPage(pageParam));
    }

    @Operation(summary = "导出分红池入账流水")
    @CommonLog("导出分红池入账流水")
    @SaCheckPermission("/finance/dividendPool/incomeLedgerExport")
    @PostMapping(value = "/finance/dividendPool/incomeLedgerExport", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void incomeLedgerExport(@RequestBody FinanceDividendPoolIncomeLedgerPageParam pageParam, HttpServletResponse response) throws IOException {
        financeDividendPoolService.incomeLedgerExport(pageParam, response);
    }

    @Operation(summary = "股东联创发放记录分页")
    @SaCheckPermission("/finance/dividendPool/distributionPage")
    @GetMapping("/finance/dividendPool/distributionPage")
    public CommonResult<Page<FinanceDividendDistributionView>> distributionPage(FinanceDividendDistributionPageParam pageParam) {
        return CommonResult.data(financeDividendPoolService.distributionPage(pageParam));
    }

    @Operation(summary = "导出股东联创分红发放")
    @CommonLog("导出股东联创分红发放")
    @SaCheckPermission("/finance/dividendPool/distributionExport")
    @PostMapping(value = "/finance/dividendPool/distributionExport", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void distributionExport(@RequestBody FinanceDividendDistributionPageParam pageParam, HttpServletResponse response) throws IOException {
        financeDividendPoolService.distributionExport(pageParam, response);
    }

    @Operation(summary = "划拨至基金池")
    @SaCheckPermission("/finance/dividendPool/transfer")
    @PostMapping("/finance/dividendPool/transfer")
    public CommonResult<String> transfer(@RequestBody @Validated FinanceDividendPoolTransferParam param) {
        financeDividendPoolService.transfer(param);
        return CommonResult.ok();
    }

    @Operation(summary = "基金池划拨记录分页")
    @SaCheckPermission("/finance/dividendPool/transferPage")
    @GetMapping("/finance/dividendPool/transferPage")
    public CommonResult<Page<FinanceDividendPoolTransferView>> transferPage(FinanceDividendPoolTransferPageParam pageParam) {
        return CommonResult.data(financeDividendPoolService.transferPage(pageParam));
    }

    @Operation(summary = "导出基金池划拨记录")
    @CommonLog("导出基金池划拨记录")
    @SaCheckPermission("/finance/dividendPool/transferExport")
    @PostMapping(value = "/finance/dividendPool/transferExport", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void transferExport(@RequestBody FinanceDividendPoolTransferPageParam pageParam, HttpServletResponse response) throws IOException {
        financeDividendPoolService.transferExport(pageParam, response);
    }

    @Operation(summary = "执行月度加权分红（默认上月）")
    @CommonLog("执行月度加权分红")
    @SaCheckPermission("/finance/dividendPool/runMonthlyDistribution")
    @PostMapping("/finance/dividendPool/runMonthlyDistribution")
    public CommonResult<FinanceDividendMonthlyRunResult> runMonthlyDistribution(
            @RequestBody @Validated FinanceDividendMonthlyRunParam param) {
        return CommonResult.data(monthlyDistributionService.runMonthly(param));
    }

    @Operation(summary = "月度业绩快照分页")
    @SaCheckPermission("/finance/dividendPool/perfMonthlyPage")
    @GetMapping("/finance/dividendPool/perfMonthlyPage")
    public CommonResult<Page<FinanceDividendPerfMonthly>> perfMonthlyPage(FinanceDividendPerfMonthlyPageParam pageParam) {
        return CommonResult.data(monthlyDistributionService.perfMonthlyPage(pageParam));
    }

    @Operation(summary = "批量确认发放")
    @CommonLog("批量确认分红发放")
    @SaCheckPermission("/finance/dividendPool/confirmDistributionPaid")
    @PostMapping("/finance/dividendPool/confirmDistributionPaid")
    public CommonResult<String> confirmDistributionPaid(@RequestBody @Validated FinanceDividendDistributionConfirmParam param) {
        monthlyDistributionService.confirmPaid(param);
        return CommonResult.ok();
    }
}
