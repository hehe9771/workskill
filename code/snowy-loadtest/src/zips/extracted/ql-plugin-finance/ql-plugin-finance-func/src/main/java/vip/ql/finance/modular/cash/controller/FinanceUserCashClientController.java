/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.degrade.HotspotAdmission;
import vip.ql.common.degrade.QlDegradeProperties;
import vip.ql.common.degrade.UserActionRateLimiter;
import vip.ql.common.pojo.CommonResult;
import vip.ql.common.util.ClientRequestInfoUtil;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.param.FinanceUserCashClientApplyParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPageParam;
import vip.ql.finance.modular.cash.result.FinanceUserCashClientResult;
import vip.ql.finance.modular.cash.result.FinanceUserCashTrialResult;
import vip.ql.finance.modular.cash.service.FinanceUserCashService;
import vip.ql.finance.modular.cash.support.FinanceWithdrawRoleSupport;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;

/**
 * C端用户提现控制器
 * @author lyq
 */
@Tag(name = "C端用户提现控制器")
@RestController
@Validated
public class FinanceUserCashClientController {

    @Resource
    private FinanceUserCashService financeUserCashService;

    @Resource
    private FinanceRuleConfigService financeRuleConfigService;

    @Resource
    private HotspotAdmission hotspotAdmission;

    @Resource
    private QlDegradeProperties degradeProperties;

    @Resource
    private UserActionRateLimiter userActionRateLimiter;

    @Operation(summary = "C端提现规则")
    @SaClientCheckLogin
    @GetMapping("/finance/cash/client/platformRules")
    public CommonResult<FinancePlatformWithdrawRulesResult> platformRules() {
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        rules.setAllowedRoleCodes(FinanceWithdrawRoleSupport.allowedRoleCodes(financeUserCashService.listWithdrawRules()));
        return CommonResult.data(rules);
    }

    @Operation(summary = "C端申请提现")
    @SaClientCheckLogin
    @PostMapping("/finance/cash/client/apply")
    public CommonResult<FinanceUserCashClientResult> apply(@RequestBody @Valid FinanceUserCashClientApplyParam applyParam,
                                                           HttpServletRequest request) {
        applyParam.setClientIp(ClientRequestInfoUtil.clientIp(request));
        applyParam.setDeviceId(ClientRequestInfoUtil.deviceId(request));
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        userActionRateLimiter.checkWithdraw(String.valueOf(userId));
        return CommonResult.data(hotspotAdmission.call(HotspotAdmission.WITHDRAW, degradeProperties.getWithdrawMaxConcurrent(),
                () -> FinanceUserCashClientResult.from(financeUserCashService.clientApply(userId, applyParam))));
    }

    @Operation(summary = "C端提现试算")
    @SaClientCheckLogin
    @PostMapping("/finance/cash/client/trial")
    public CommonResult<FinanceUserCashTrialResult> trial(
            @RequestBody @Valid FinanceUserCashClientApplyParam applyParam, HttpServletRequest request) {
        applyParam.setClientIp(ClientRequestInfoUtil.clientIp(request));
        applyParam.setDeviceId(ClientRequestInfoUtil.deviceId(request));
        return CommonResult.data(financeUserCashService.trial(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), applyParam));
    }

    @Operation(summary = "C端我的提现记录")
    @SaClientCheckLogin
    @GetMapping("/finance/cash/client/myPage")
    public CommonResult<Page<FinanceUserCashClientResult>> myPage(FinanceUserCashPageParam pageParam) {
        Page<FinanceUserCash> source = financeUserCashService.clientPage(Long.valueOf(StpClientUtil.getLoginIdAsString()), pageParam);
        Page<FinanceUserCashClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(FinanceUserCashClientResult::from).toList());
        return CommonResult.data(result);
    }
}
