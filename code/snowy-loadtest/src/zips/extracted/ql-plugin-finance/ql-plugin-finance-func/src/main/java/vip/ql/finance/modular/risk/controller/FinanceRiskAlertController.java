/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.controller;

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
import vip.ql.finance.modular.risk.entity.FinanceRiskAlert;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertBatchHandleParam;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertHandleParam;
import vip.ql.finance.modular.risk.param.FinanceRiskAlertPageParam;
import vip.ql.finance.modular.risk.service.FinanceRiskAlertService;

import java.io.IOException;

/**
 * 财务风控预警B端控制器
 * @author lyq
 */
@Tag(name = "财务风控预警B端控制器")
@RestController
@Validated
public class FinanceRiskAlertController {

    @Resource
    private FinanceRiskAlertService financeRiskAlertService;

    @Operation(summary = "风控预警分页")
    @SaCheckPermission("/finance/risk/alert/page")
    @GetMapping("/finance/risk/alert/page")
    public CommonResult<Page<FinanceRiskAlert>> page(FinanceRiskAlertPageParam pageParam) {
        return CommonResult.data(financeRiskAlertService.page(pageParam));
    }

    @Operation(summary = "导出风控预警")
    @CommonLog("导出财务风控预警")
    @SaCheckPermission("/finance/risk/alert/export")
    @PostMapping(value = "/finance/risk/alert/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody FinanceRiskAlertPageParam pageParam, HttpServletResponse response) throws IOException {
        financeRiskAlertService.export(pageParam, response);
    }

    @Operation(summary = "处理风控预警")
    @CommonLog("处理风控预警")
    @SaCheckPermission("/finance/risk/alert/handle")
    @PostMapping("/finance/risk/alert/handle")
    public CommonResult<String> handle(@RequestBody @Valid FinanceRiskAlertHandleParam handleParam) {
        financeRiskAlertService.handle(StpLoginUserUtil.getLoginUser().getId(), handleParam);
        return CommonResult.ok();
    }

    @Operation(summary = "批量处理风控预警")
    @CommonLog("批量处理风控预警")
    @SaCheckPermission("/finance/risk/alert/batchHandle")
    @PostMapping("/finance/risk/alert/batchHandle")
    public CommonResult<String> batchHandle(@RequestBody @Valid FinanceRiskAlertBatchHandleParam batchParam) {
        financeRiskAlertService.batchHandle(StpLoginUserUtil.getLoginUser().getId(), batchParam);
        return CommonResult.ok();
    }
}
