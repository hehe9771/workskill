/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.controller;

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
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRedPacketRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRevenueRulesResult;
import vip.ql.finance.modular.rule.result.FinanceOrderPayRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;
import vip.ql.finance.modular.rule.result.FinanceReconciliationRulesResult;
import vip.ql.finance.modular.rule.result.FinanceReportPushRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.signin.api.SignInApi;
import vip.ql.signin.api.param.SignInUserDrawPageParam;
import vip.ql.signin.api.param.SignInUserDrawSaveParam;
import vip.ql.signin.api.result.SignInUserDrawResult;

/**
 * 财务规则配置B端控制器
 * @author lyq
 */
@Tag(name = "财务规则配置B端控制器")
@RestController
@Validated
public class FinanceRuleConfigController {

    @Resource
    private FinanceRuleConfigService financeRuleConfigService;
    @Resource
    private SignInApi signInApi;

    @Operation(summary = "红包全局规则")
    @SaCheckPermission("/finance/redPacket/rules")
    @GetMapping("/finance/redPacket/rules")
    public CommonResult<FinanceRedPacketRulesResult> redPacketRules() {
        return CommonResult.data(financeRuleConfigService.getRedPacketRules());
    }

    @Operation(summary = "保存红包全局规则")
    @CommonLog("保存红包全局规则")
    @SaCheckPermission("/finance/redPacket/rules/save")
    @PostMapping("/finance/redPacket/rules/save")
    public CommonResult<String> saveRedPacketRules(@RequestBody @Valid FinanceRedPacketRulesResult rules) {
        financeRuleConfigService.saveRedPacketRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "用户抽奖名单分页")
    @SaCheckPermission("/finance/redPacket/rules")
    @GetMapping("/finance/redPacket/userDraw/page")
    public CommonResult<Page<SignInUserDrawResult>> pageUserDraw(SignInUserDrawPageParam param) {
        return CommonResult.data(signInApi.pageUserDraw(param));
    }

    @Operation(summary = "保存用户抽奖名单")
    @CommonLog("保存用户抽奖名单")
    @SaCheckPermission("/finance/redPacket/rules/save")
    @PostMapping("/finance/redPacket/userDraw/save")
    public CommonResult<String> saveUserDraw(@RequestBody SignInUserDrawSaveParam param) {
        signInApi.saveUserDraw(param);
        return CommonResult.ok();
    }

    @Operation(summary = "删除用户抽奖名单")
    @CommonLog("删除用户抽奖名单")
    @SaCheckPermission("/finance/redPacket/rules/save")
    @PostMapping("/finance/redPacket/userDraw/delete")
    public CommonResult<String> deleteUserDraw(@RequestBody SignInUserDrawSaveParam param) {
        signInApi.deleteUserDraw(param);
        return CommonResult.ok();
    }

    @Operation(summary = "风控规则")
    @SaCheckPermission("/finance/risk/rules")
    @GetMapping("/finance/risk/rules")
    public CommonResult<FinanceRiskRulesResult> riskRules() {
        return CommonResult.data(financeRuleConfigService.getRiskRules());
    }

    @Operation(summary = "保存风控规则")
    @CommonLog("保存风控规则")
    @SaCheckPermission("/finance/risk/rules/save")
    @PostMapping("/finance/risk/rules/save")
    public CommonResult<String> saveRiskRules(@RequestBody @Valid FinanceRiskRulesResult rules) {
        financeRuleConfigService.saveRiskRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "平台提现规则")
    @SaCheckPermission("/finance/withdraw/platformRules")
    @GetMapping("/finance/withdraw/platformRules")
    public CommonResult<FinancePlatformWithdrawRulesResult> platformWithdrawRules() {
        return CommonResult.data(financeRuleConfigService.getPlatformWithdrawRules());
    }

    @Operation(summary = "保存平台提现规则")
    @CommonLog("保存平台提现规则")
    @SaCheckPermission("/finance/withdraw/platformRules")
    @PostMapping("/finance/withdraw/platformRules")
    public CommonResult<String> savePlatformWithdrawRules(@RequestBody @Valid FinancePlatformWithdrawRulesResult rules) {
        financeRuleConfigService.savePlatformWithdrawRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "佣金规则配置")
    @SaCheckPermission("/finance/revenue/rules")
    @GetMapping("/finance/revenue/rules")
    public CommonResult<FinanceRevenueRulesResult> revenueRules() {
        return CommonResult.data(financeRuleConfigService.getRevenueRules());
    }

    @Operation(summary = "保存佣金规则配置")
    @CommonLog("保存佣金规则配置")
    @SaCheckPermission("/finance/revenue/rules/save")
    @PostMapping("/finance/revenue/rules/save")
    public CommonResult<String> saveRevenueRules(@RequestBody FinanceRevenueRulesResult rules) {
        financeRuleConfigService.saveRevenueRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "转账限额配置")
    @SaCheckPermission("/finance/transfer/rules")
    @GetMapping("/finance/transfer/rules")
    public CommonResult<FinanceTransferLimitRulesResult> transferRules() {
        return CommonResult.data(financeRuleConfigService.getTransferLimitRules());
    }

    @Operation(summary = "保存转账限额配置")
    @CommonLog("保存转账限额配置")
    @SaCheckPermission("/finance/transfer/rules/save")
    @PostMapping("/finance/transfer/rules/save")
    public CommonResult<String> saveTransferRules(@RequestBody FinanceTransferLimitRulesResult rules) {
        financeRuleConfigService.saveTransferLimitRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "转账手续费规则")
    @SaCheckPermission("/finance/fee/rules")
    @GetMapping("/finance/fee/rules")
    public CommonResult<FinanceTransferFeeRulesResult> transferFeeRules() {
        return CommonResult.data(financeRuleConfigService.getTransferFeeRules());
    }

    @Operation(summary = "保存转账手续费规则")
    @CommonLog("保存转账手续费规则")
    @SaCheckPermission("/finance/fee/rules/save")
    @PostMapping("/finance/fee/rules/save")
    public CommonResult<String> saveTransferFeeRules(@RequestBody FinanceTransferFeeRulesResult rules) {
        financeRuleConfigService.saveTransferFeeRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "退款金去向配置")
    @SaCheckPermission("/finance/refundFund/rules")
    @GetMapping("/finance/refundFund/rules")
    public CommonResult<FinanceRefundFundRulesResult> refundFundRules() {
        return CommonResult.data(financeRuleConfigService.getRefundFundRules());
    }

    @Operation(summary = "保存退款金去向配置")
    @CommonLog("保存退款金去向配置")
    @SaCheckPermission("/finance/refundFund/rules/save")
    @PostMapping("/finance/refundFund/rules/save")
    public CommonResult<String> saveRefundFundRules(@RequestBody FinanceRefundFundRulesResult rules) {
        financeRuleConfigService.saveRefundFundRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "自动对账配置")
    @SaCheckPermission("/finance/reconciliation/rules")
    @GetMapping("/finance/reconciliation/rules")
    public CommonResult<FinanceReconciliationRulesResult> reconciliationRules() {
        return CommonResult.data(financeRuleConfigService.getReconciliationRules());
    }

    @Operation(summary = "保存自动对账配置")
    @CommonLog("保存自动对账配置")
    @SaCheckPermission("/finance/reconciliation/rules/save")
    @PostMapping("/finance/reconciliation/rules/save")
    public CommonResult<String> saveReconciliationRules(@RequestBody FinanceReconciliationRulesResult rules) {
        financeRuleConfigService.saveReconciliationRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "报表推送配置")
    @SaCheckPermission("/finance/report/pushRules")
    @GetMapping("/finance/report/pushRules")
    public CommonResult<FinanceReportPushRulesResult> reportPushRules() {
        return CommonResult.data(financeRuleConfigService.getReportPushRules());
    }

    @Operation(summary = "保存报表推送配置")
    @CommonLog("保存报表推送配置")
    @SaCheckPermission("/finance/report/pushRules/save")
    @PostMapping("/finance/report/pushRules/save")
    public CommonResult<String> saveReportPushRules(@RequestBody FinanceReportPushRulesResult rules) {
        financeRuleConfigService.saveReportPushRules(rules);
        return CommonResult.ok();
    }

    @Operation(summary = "订单支付配置")
    @SaCheckPermission("/finance/orderPay/rules")
    @GetMapping("/finance/orderPay/rules")
    public CommonResult<FinanceOrderPayRulesResult> orderPayRules() {
        return CommonResult.data(financeRuleConfigService.getOrderPayRules());
    }

    @Operation(summary = "保存订单支付配置")
    @CommonLog("保存订单支付配置")
    @SaCheckPermission("/finance/orderPay/rules/save")
    @PostMapping("/finance/orderPay/rules/save")
    public CommonResult<String> saveOrderPayRules(@RequestBody FinanceOrderPayRulesResult rules) {
        financeRuleConfigService.saveOrderPayRules(rules);
        return CommonResult.ok();
    }
}
