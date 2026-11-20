/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.payeechange.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardAuditParam;
import vip.ql.finance.modular.bankcard.service.FinanceUserBankCardService;
import vip.ql.finance.modular.payeechange.entity.FinancePayeeChange;
import vip.ql.finance.modular.payeechange.param.FinancePayeeChangePageParam;
import vip.ql.finance.modular.payeechange.service.FinancePayeeChangeService;

/**
 * 收款账户变更审核。权限沿用银行卡审核，避免另开菜单。
 */
@Tag(name = "收款账户变更审核")
@RestController
@Validated
public class FinancePayeeChangeController {

    @Resource
    private FinancePayeeChangeService financePayeeChangeService;

    @Resource
    private FinanceUserBankCardService financeUserBankCardService;

    @Operation(summary = "账户变更分页")
    @SaCheckPermission("/finance/bankCard/page")
    @GetMapping("/finance/bankCard/change/page")
    public CommonResult<Page<FinancePayeeChange>> page(FinancePayeeChangePageParam pageParam) {
        return CommonResult.data(financePayeeChangeService.page(pageParam));
    }

    @Operation(summary = "账户变更通过")
    @CommonLog("收款账户变更通过")
    @SaCheckPermission("/finance/bankCard/auditPass")
    @PostMapping("/finance/bankCard/change/auditPass")
    public CommonResult<String> auditPass(@RequestBody @Valid FinanceUserBankCardAuditParam param) {
        FinancePayeeChange change = financePayeeChangeService.requirePending(param.getId());
        if ("bank".equalsIgnoreCase(change.getPayeeType())) {
            financeUserBankCardService.applyBoundChange(change.getUserId(), change.getPayeeId(),
                    change.getAccountName(), change.getBankName(), change.getAccountNo(), change.getBranchName());
        } else {
            financePayeeChangeService.applyJsonAccount(change);
        }
        financePayeeChangeService.markApproved(param.getId(), StpLoginUserUtil.getLoginUser().getId());
        return CommonResult.ok();
    }

    @Operation(summary = "账户变更拒绝")
    @CommonLog("收款账户变更拒绝")
    @SaCheckPermission("/finance/bankCard/auditReject")
    @PostMapping("/finance/bankCard/change/auditReject")
    public CommonResult<String> auditReject(@RequestBody @Valid FinanceUserBankCardAuditParam param) {
        financePayeeChangeService.markRejected(param.getId(), StpLoginUserUtil.getLoginUser().getId(),
                param.getAuditRemark());
        return CommonResult.ok();
    }
}
