/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.revenue.param.FinanceRevenueBatchSettleParam;
import vip.ql.finance.modular.revenue.param.FinanceRevenuePageParam;
import vip.ql.finance.modular.revenue.param.FinanceRevenueSettleParam;
import vip.ql.finance.modular.revenue.result.FinanceRevenueSummaryResult;
import vip.ql.finance.modular.revenue.result.FinanceRevenueView;
import vip.ql.finance.modular.revenue.service.FinanceRevenueService;

import java.io.IOException;

/**
 * 入账管理B端控制器
 * @author lyq
 */
@Tag(name = "入账管理B端控制器")
@RestController
@Validated
public class FinanceRevenueController {

    @Resource
    private FinanceRevenueService financeRevenueService;

    @Operation(summary = "入账明细分页")
    @SaCheckPermission("/finance/revenue/page")
    @GetMapping("/finance/revenue/page")
    public CommonResult<Page<FinanceRevenueView>> page(FinanceRevenuePageParam pageParam) {
        return CommonResult.data(financeRevenueService.page(pageParam));
    }

    @Operation(summary = "导出入账明细")
    @CommonLog("导出入账明细")
    @SaCheckPermission("/finance/revenue/export")
    @PostMapping(value = "/finance/revenue/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody FinanceRevenuePageParam pageParam, HttpServletResponse response) throws IOException {
        financeRevenueService.export(pageParam, response);
    }

    @Operation(summary = "入账统计")
    @SaCheckPermission("/finance/revenue/summary")
    @GetMapping("/finance/revenue/summary")
    public CommonResult<FinanceRevenueSummaryResult> summary() {
        return CommonResult.data(financeRevenueService.summary());
    }

    @Operation(summary = "确认入账")
    @CommonLog("确认入账")
    @SaCheckPermission("/finance/revenue/confirmSettle")
    @PostMapping("/finance/revenue/confirmSettle")
    public CommonResult<String> confirmSettle(@RequestBody @Valid FinanceRevenueSettleParam settleParam) {
        financeRevenueService.confirmSettle(StpLoginUserUtil.getLoginUser().getId(), settleParam);
        return CommonResult.ok();
    }

    @Operation(summary = "批量确认入账")
    @CommonLog("批量确认入账")
    @SaCheckPermission("/finance/revenue/batchConfirmSettle")
    @PostMapping("/finance/revenue/batchConfirmSettle")
    public CommonResult<String> batchConfirmSettle(@RequestBody @Valid FinanceRevenueBatchSettleParam batchParam) {
        financeRevenueService.batchConfirmSettle(StpLoginUserUtil.getLoginUser().getId(), batchParam);
        return CommonResult.ok();
    }

    @Operation(summary = "重试入账")
    @CommonLog("重试入账")
    @SaCheckPermission("/finance/revenue/retry")
    @PostMapping("/finance/revenue/retry")
    public CommonResult<String> retry(@RequestBody @Valid FinanceRevenueSettleParam settleParam) {
        financeRevenueService.retry(StpLoginUserUtil.getLoginUser().getId(), settleParam);
        return CommonResult.ok();
    }

    @Operation(summary = "批量重试入账")
    @CommonLog("批量重试入账")
    @SaCheckPermission("/finance/revenue/batchRetry")
    @PostMapping("/finance/revenue/batchRetry")
    public CommonResult<String> batchRetry(@RequestBody @Valid FinanceRevenueBatchSettleParam batchParam) {
        financeRevenueService.batchRetry(StpLoginUserUtil.getLoginUser().getId(), batchParam);
        return CommonResult.ok();
    }
}
