/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.audit.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.audit.param.FinanceAuditIdParam;
import vip.ql.finance.modular.audit.param.FinanceAuditPageParam;
import vip.ql.finance.modular.audit.result.FinanceAuditSummaryResult;
import vip.ql.finance.modular.audit.result.FinanceAuditView;
import vip.ql.finance.modular.audit.service.FinanceAuditService;

/**
 * 财务审计B端控制器
 * @author lyq
 */
@Tag(name = "财务审计B端控制器")
@RestController
@Validated
public class FinanceAuditController {

    @Resource
    private FinanceAuditService financeAuditService;

    @Operation(summary = "审计日志分页")
    @SaCheckPermission("/finance/audit/page")
    @GetMapping("/finance/audit/page")
    public CommonResult<Page<FinanceAuditView>> page(FinanceAuditPageParam pageParam) {
        return CommonResult.data(financeAuditService.page(pageParam));
    }

    @Operation(summary = "审计统计")
    @SaCheckPermission("/finance/audit/summary")
    @GetMapping("/finance/audit/summary")
    public CommonResult<FinanceAuditSummaryResult> summary() {
        return CommonResult.data(financeAuditService.summary());
    }

    @Operation(summary = "审计详情")
    @SaCheckPermission("/finance/audit/detail")
    @GetMapping("/finance/audit/detail")
    public CommonResult<FinanceAuditView> detail(@Valid FinanceAuditIdParam idParam) {
        return CommonResult.data(financeAuditService.detail(idParam));
    }
}
