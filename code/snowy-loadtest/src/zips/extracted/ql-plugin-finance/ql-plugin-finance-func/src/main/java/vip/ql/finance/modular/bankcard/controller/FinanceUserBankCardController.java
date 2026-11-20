/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard.controller;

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
import vip.ql.finance.modular.bankcard.entity.FinanceUserBankCard;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardAuditParam;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardPageParam;
import vip.ql.finance.modular.bankcard.service.FinanceUserBankCardService;

/**
 * 用户银行卡审核
 */
@Tag(name = "用户银行卡审核")
@RestController
@Validated
public class FinanceUserBankCardController {

    @Resource
    private FinanceUserBankCardService financeUserBankCardService;

    @Operation(summary = "银行卡分页")
    @SaCheckPermission("/finance/bankCard/page")
    @GetMapping("/finance/bankCard/page")
    public CommonResult<Page<FinanceUserBankCard>> page(FinanceUserBankCardPageParam pageParam) {
        return CommonResult.data(financeUserBankCardService.page(pageParam));
    }

    @Operation(summary = "银行卡审核通过")
    @CommonLog("银行卡审核通过")
    @SaCheckPermission("/finance/bankCard/auditPass")
    @PostMapping("/finance/bankCard/auditPass")
    public CommonResult<String> auditPass(@RequestBody @Valid FinanceUserBankCardAuditParam param) {
        financeUserBankCardService.auditPass(StpLoginUserUtil.getLoginUser().getId(), param);
        return CommonResult.ok();
    }

    @Operation(summary = "银行卡审核拒绝")
    @CommonLog("银行卡审核拒绝")
    @SaCheckPermission("/finance/bankCard/auditReject")
    @PostMapping("/finance/bankCard/auditReject")
    public CommonResult<String> auditReject(@RequestBody @Valid FinanceUserBankCardAuditParam param) {
        financeUserBankCardService.auditReject(StpLoginUserUtil.getLoginUser().getId(), param);
        return CommonResult.ok();
    }
}
