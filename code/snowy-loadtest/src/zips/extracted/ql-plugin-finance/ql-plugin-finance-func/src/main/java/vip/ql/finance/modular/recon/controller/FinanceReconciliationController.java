/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.controller;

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
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDay;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDiff;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDayPageParam;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDiffHandleParam;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDiffPageParam;
import vip.ql.finance.modular.recon.param.FinanceReconciliationRunParam;
import vip.ql.finance.modular.recon.service.FinanceReconciliationDayService;
import vip.ql.finance.modular.recon.service.FinanceReconciliationDiffService;

import java.io.IOException;
import java.time.LocalDate;

/**
 * 财务对账B端控制器
 * @author lyq
 */
@Tag(name = "财务对账B端控制器")
@RestController
@Validated
public class FinanceReconciliationController {

    @Resource
    private FinanceReconciliationDayService financeReconciliationDayService;

    @Resource
    private FinanceReconciliationDiffService financeReconciliationDiffService;

    @Operation(summary = "日对账单分页")
    @SaCheckPermission("/finance/reconciliation/day/page")
    @GetMapping("/finance/reconciliation/day/page")
    public CommonResult<Page<FinanceReconciliationDay>> dayPage(FinanceReconciliationDayPageParam pageParam) {
        return CommonResult.data(financeReconciliationDayService.page(pageParam));
    }

    @Operation(summary = "导出日对账单")
    @CommonLog("导出日对账单")
    @SaCheckPermission("/finance/reconciliation/day/export")
    @PostMapping(value = "/finance/reconciliation/day/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void dayExport(@RequestBody FinanceReconciliationDayPageParam pageParam, HttpServletResponse response) throws IOException {
        financeReconciliationDayService.export(pageParam, response);
    }

    @Operation(summary = "对账差异分页")
    @SaCheckPermission("/finance/reconciliation/diff/page")
    @GetMapping("/finance/reconciliation/diff/page")
    public CommonResult<Page<FinanceReconciliationDiff>> diffPage(FinanceReconciliationDiffPageParam pageParam) {
        return CommonResult.data(financeReconciliationDiffService.page(pageParam));
    }

    @Operation(summary = "导出对账差异明细")
    @CommonLog("导出对账差异明细")
    @SaCheckPermission("/finance/reconciliation/diff/export")
    @PostMapping(value = "/finance/reconciliation/diff/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void diffExport(@RequestBody FinanceReconciliationDiffPageParam pageParam, HttpServletResponse response) throws IOException {
        financeReconciliationDiffService.export(pageParam, response);
    }

    @Operation(summary = "处理对账差异")
    @CommonLog("处理对账差异")
    @SaCheckPermission("/finance/reconciliation/diff/handle")
    @PostMapping("/finance/reconciliation/diff/handle")
    public CommonResult<String> diffHandle(@RequestBody @Valid FinanceReconciliationDiffHandleParam handleParam) {
        financeReconciliationDiffService.handle(StpLoginUserUtil.getLoginUser().getId(), handleParam);
        return CommonResult.ok();
    }

    @Operation(summary = "执行日对账")
    @CommonLog("执行日对账")
    @SaCheckPermission("/finance/reconciliation/run")
    @PostMapping("/finance/reconciliation/run")
    public CommonResult<FinanceReconciliationDay> run(@RequestBody(required = false) FinanceReconciliationRunParam param) {
        if (param != null && param.getReconDate() != null) {
            // 仅支持对前7天（不含今天）执行对账；对账完成后不允许修改（同日已有记录直接返回）
            LocalDate reconDate = param.getReconDate();
            if (reconDate.isAfter(LocalDate.now().minusDays(1)) || reconDate.isBefore(LocalDate.now().minusDays(7))) {
                throw new CommonException("仅支持对前7天（不含今天）执行对账");
            }
            return CommonResult.data(financeReconciliationDayService.runManual(reconDate, param.getActualBalance()));
        }
        FinanceReconciliationDay day = param != null && param.getActualBalance() != null
                ? financeReconciliationDayService.runManual(LocalDate.now(), param.getActualBalance())
                : financeReconciliationDayService.runDaily(LocalDate.now().minusDays(1));
        return CommonResult.data(day);
    }
}
