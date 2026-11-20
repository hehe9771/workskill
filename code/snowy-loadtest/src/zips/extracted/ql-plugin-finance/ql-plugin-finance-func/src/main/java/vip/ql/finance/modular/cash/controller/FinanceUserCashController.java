/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.controller;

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
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.param.FinanceUserCashAuditParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashBatchAuditParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashIdParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPageParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayFailParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayParam;
import vip.ql.finance.modular.cash.param.FinanceWithdrawRuleSaveParam;
import vip.ql.finance.modular.cash.result.FinanceUserCashSummaryResult;
import vip.ql.finance.modular.cash.service.FinanceUserCashService;

import java.io.IOException;
import java.util.List;

/**
 * 用户提现审核B端控制器
 * @author lyq
 */
@Tag(name = "用户提现审核B端控制器")
@RestController
@Validated
public class FinanceUserCashController {

    @Resource
    private FinanceUserCashService financeUserCashService;

    @Operation(summary = "提现申请分页")
    @SaCheckPermission("/finance/cash/page")
    @GetMapping("/finance/cash/page")
    public CommonResult<Page<FinanceUserCash>> page(FinanceUserCashPageParam pageParam) {
        return CommonResult.data(financeUserCashService.page(pageParam));
    }

    @Operation(summary = "导出提现记录")
    @CommonLog("导出财务提现记录")
    @SaCheckPermission("/finance/cash/export")
    @PostMapping(value = "/finance/cash/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody FinanceUserCashPageParam pageParam, HttpServletResponse response) throws IOException {
        financeUserCashService.export(pageParam, response);
    }

    @Operation(summary = "提现统计")
    @SaCheckPermission("/finance/cash/summary")
    @GetMapping("/finance/cash/summary")
    public CommonResult<FinanceUserCashSummaryResult> summary() {
        return CommonResult.data(financeUserCashService.summary());
    }

    @Operation(summary = "提现详情")
    @SaCheckPermission("/finance/cash/detail")
    @GetMapping("/finance/cash/detail")
    public CommonResult<FinanceUserCash> detail(@Valid FinanceUserCashIdParam idParam) {
        return CommonResult.data(financeUserCashService.queryEntity(idParam.getId()));
    }

    @Operation(summary = "提现审核通过")
    @CommonLog("提现审核通过")
    @SaCheckPermission("/finance/cash/auditPass")
    @PostMapping("/finance/cash/auditPass")
    public CommonResult<String> auditPass(@RequestBody @Valid FinanceUserCashAuditParam auditParam) {
        financeUserCashService.auditPass(StpLoginUserUtil.getLoginUser().getId(), auditParam);
        return CommonResult.ok();
    }

    @Operation(summary = "提现审核拒绝")
    @CommonLog("提现审核拒绝")
    @SaCheckPermission("/finance/cash/auditReject")
    @PostMapping("/finance/cash/auditReject")
    public CommonResult<String> auditReject(@RequestBody @Valid FinanceUserCashAuditParam auditParam) {
        financeUserCashService.auditReject(StpLoginUserUtil.getLoginUser().getId(), auditParam);
        return CommonResult.ok();
    }

    @Operation(summary = "取消提现申请")
    @CommonLog("取消提现申请")
    @SaCheckPermission("/finance/cash/cancel")
    @PostMapping("/finance/cash/cancel")
    public CommonResult<String> cancel(@RequestBody @Valid FinanceUserCashAuditParam auditParam) {
        financeUserCashService.cancel(StpLoginUserUtil.getLoginUser().getId(), auditParam);
        return CommonResult.ok();
    }

    @Operation(summary = "批量取消提现申请")
    @CommonLog("批量取消提现申请")
    @SaCheckPermission("/finance/cash/batchCancel")
    @PostMapping("/finance/cash/batchCancel")
    public CommonResult<String> batchCancel(@RequestBody @Valid FinanceUserCashBatchAuditParam batchParam) {
        financeUserCashService.batchCancel(StpLoginUserUtil.getLoginUser().getId(), batchParam);
        return CommonResult.ok();
    }

    @Operation(summary = "批量提现审核通过")
    @CommonLog("批量提现审核通过")
    @SaCheckPermission("/finance/cash/batchAuditPass")
    @PostMapping("/finance/cash/batchAuditPass")
    public CommonResult<String> batchAuditPass(@RequestBody @Valid FinanceUserCashBatchAuditParam batchParam) {
        financeUserCashService.batchAuditPass(StpLoginUserUtil.getLoginUser().getId(), batchParam);
        return CommonResult.ok();
    }

    @Operation(summary = "批量提现审核拒绝")
    @CommonLog("批量提现审核拒绝")
    @SaCheckPermission("/finance/cash/batchAuditReject")
    @PostMapping("/finance/cash/batchAuditReject")
    public CommonResult<String> batchAuditReject(@RequestBody @Valid FinanceUserCashBatchAuditParam batchParam) {
        financeUserCashService.batchAuditReject(StpLoginUserUtil.getLoginUser().getId(), batchParam);
        return CommonResult.ok();
    }

    @Operation(summary = "发起打款")
    @CommonLog("提现发起打款")
    @SaCheckPermission("/finance/cash/pay")
    @PostMapping("/finance/cash/pay")
    public CommonResult<String> pay(@RequestBody @Valid FinanceUserCashPayParam payParam) {
        financeUserCashService.pay(payParam);
        return CommonResult.ok();
    }

    @Operation(summary = "标记打款成功")
    @CommonLog("提现标记打款成功")
    @SaCheckPermission("/finance/cash/markPaySuccess")
    @PostMapping("/finance/cash/markPaySuccess")
    public CommonResult<String> markPaySuccess(@RequestBody @Valid FinanceUserCashPayParam payParam) {
        financeUserCashService.markPaySuccess(payParam);
        return CommonResult.ok();
    }

    @Operation(summary = "标记打款失败")
    @CommonLog("提现标记打款失败")
    @SaCheckPermission("/finance/cash/markPayFail")
    @PostMapping("/finance/cash/markPayFail")
    public CommonResult<String> markPayFail(@RequestBody @Valid FinanceUserCashPayFailParam failParam) {
        financeUserCashService.markPayFail(failParam);
        return CommonResult.ok();
    }

    @Operation(summary = "提现规则列表")
    @SaCheckPermission("/finance/cash/withdrawRules")
    @GetMapping("/finance/cash/withdrawRules")
    public CommonResult<List<FinanceWithdrawRuleSaveParam.RuleItem>> withdrawRules() {
        return CommonResult.data(financeUserCashService.listWithdrawRules());
    }

    @Operation(summary = "保存提现规则")
    @CommonLog("保存提现规则")
    @SaCheckPermission("/finance/cash/saveWithdrawRules")
    @PostMapping("/finance/cash/saveWithdrawRules")
    public CommonResult<String> saveWithdrawRules(@RequestBody @Valid FinanceWithdrawRuleSaveParam saveParam) {
        financeUserCashService.saveWithdrawRules(saveParam);
        return CommonResult.ok();
    }
}
