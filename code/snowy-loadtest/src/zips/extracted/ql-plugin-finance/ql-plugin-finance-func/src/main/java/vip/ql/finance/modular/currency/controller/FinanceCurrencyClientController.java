/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.param.FinanceCommissionConvertParam;
import vip.ql.finance.modular.currency.param.FinanceCurrencyClientPageParam;
import vip.ql.finance.modular.currency.result.FinanceCommissionClientRulesResult;
import vip.ql.finance.modular.currency.result.FinanceCommissionConvertResult;
import vip.ql.finance.modular.currency.result.FinanceCommissionRecipientResult;
import vip.ql.finance.modular.currency.result.FinanceSubsidyGoldSummaryResult;
import vip.ql.finance.modular.currency.result.FinanceCurrencyAccountClientResult;
import vip.ql.finance.modular.currency.result.FinanceCurrencyFlowClientResult;
import vip.ql.finance.modular.currency.service.FinanceCurrencyAccountService;

import java.util.List;

/**
 * C端货币控制器
 *
 * @author lyq
 */
@Tag(name = "C端货币控制器")
@RestController
@Validated
public class FinanceCurrencyClientController {

    @Resource
    private FinanceCurrencyAccountService financeCurrencyAccountService;

    @Operation(summary = "C端货币账户列表")
    @SaClientCheckLogin
    @GetMapping("/finance/currency/client/account/list")
    public CommonResult<List<FinanceCurrencyAccountClientResult>> accountList() {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        List<FinanceCurrencyAccountClientResult> result = financeCurrencyAccountService.listByUser(userId).stream()
                .map(FinanceCurrencyAccountClientResult::from).toList();
        return CommonResult.data(result);
    }

    @Operation(summary = "C端货币流水分页")
    @SaClientCheckLogin
    @GetMapping("/finance/currency/client/flow/page")
    public CommonResult<Page<FinanceCurrencyFlowClientResult>> flowPage(FinanceCurrencyClientPageParam pageParam) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        Page<FinanceCurrencyTradeFlow> source = financeCurrencyAccountService.flowPage(userId, pageParam);
        Page<FinanceCurrencyFlowClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(FinanceCurrencyFlowClientResult::from).toList());
        return CommonResult.data(result);
    }

    @Operation(summary = "C端当前角色佣金转出开关")
    @SaClientCheckLogin
    @GetMapping("/finance/currency/client/commission/rules")
    public CommonResult<FinanceCommissionClientRulesResult> commissionRules(
            @RequestParam(required = false) String roleCode) {
        return CommonResult.data(financeCurrencyAccountService.commissionClientRules(roleCode));
    }

    @Operation(summary = "查询佣金转入用户")
    @SaClientCheckLogin
    @GetMapping("/finance/currency/client/commission/recipient")
    public CommonResult<FinanceCommissionRecipientResult> commissionRecipient(@RequestParam String userCode) {
        return CommonResult.data(financeCurrencyAccountService.lookupCommissionRecipient(userCode));
    }

    @Operation(summary = "C端补贴金汇总")
    @SaClientCheckLogin
    @GetMapping("/finance/currency/client/commission/subsidy")
    public CommonResult<FinanceSubsidyGoldSummaryResult> subsidyGoldSummary() {
        return CommonResult.data(financeCurrencyAccountService.subsidyGoldSummary(
                Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @Operation(summary = "C端佣金转余额或补贴券")
    @SaClientCheckLogin
    @CommonLog("佣金转出")
    @PostMapping("/finance/currency/client/commission/convert")
    public CommonResult<FinanceCommissionConvertResult> convertCommission(
            @RequestBody @Valid FinanceCommissionConvertParam param) {
        return CommonResult.data(financeCurrencyAccountService.convertCommission(
                Long.valueOf(StpClientUtil.getLoginIdAsString()), param));
    }
}
