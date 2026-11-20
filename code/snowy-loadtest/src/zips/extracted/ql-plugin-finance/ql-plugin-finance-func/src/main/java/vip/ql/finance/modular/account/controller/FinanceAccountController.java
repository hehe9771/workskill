/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.account.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import vip.ql.finance.modular.account.param.FinanceAccountPageParam;
import vip.ql.finance.modular.account.result.FinanceAccountRoleCountResult;
import vip.ql.finance.modular.account.result.FinanceAccountSummaryResult;
import vip.ql.finance.modular.account.result.FinanceAccountView;
import vip.ql.finance.modular.account.service.FinanceAccountService;

import java.io.IOException;
import java.util.List;

/**
 * 财务账户B端控制器
 * @author lyq
 */
@Tag(name = "财务账户B端控制器")
@RestController
@Validated
public class FinanceAccountController {

    @Resource
    private FinanceAccountService financeAccountService;

    @Operation(summary = "账户分页")
    @SaCheckPermission("/finance/account/page")
    @GetMapping("/finance/account/page")
    public CommonResult<Page<FinanceAccountView>> page(FinanceAccountPageParam pageParam) {
        return CommonResult.data(financeAccountService.page(pageParam));
    }

    @Operation(summary = "导出财务账户")
    @CommonLog("导出财务账户")
    @SaCheckPermission("/finance/account/export")
    @PostMapping(value = "/finance/account/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody FinanceAccountPageParam pageParam, HttpServletResponse response) throws IOException {
        financeAccountService.export(pageParam, response);
    }

    @Operation(summary = "账户统计")
    @SaCheckPermission("/finance/account/summary")
    @GetMapping("/finance/account/summary")
    public CommonResult<FinanceAccountSummaryResult> summary(
            @Parameter(description = "角色标签，空为全部") String identityTag) {
        return CommonResult.data(financeAccountService.summary(identityTag));
    }

    @Operation(summary = "各角色账户数量统计")
    @SaCheckPermission("/finance/account/roleCounts")
    @GetMapping("/finance/account/roleCounts")
    public CommonResult<List<FinanceAccountRoleCountResult>> roleCounts(FinanceAccountPageParam pageParam) {
        return CommonResult.data(financeAccountService.roleCounts(pageParam));
    }
}
