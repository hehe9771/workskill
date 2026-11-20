/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.controller;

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
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositIdParam;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositPageParam;
import vip.ql.finance.modular.agentdeposit.service.FinanceAgentDepositService;

import java.io.IOException;

/**
 * 区域代理订金管理B端控制器（确认到账 / 退款）
 * @author lyq
 */
@Tag(name = "区域代理订金管理B端控制器")
@RestController
@Validated
public class FinanceAgentDepositController {

    @Resource
    private FinanceAgentDepositService financeAgentDepositService;

    @Operation(summary = "订金申请分页")
    @SaCheckPermission("/finance/agentDeposit/page")
    @GetMapping("/finance/agentDeposit/page")
    public CommonResult<Page<BizRole>> page(FinanceAgentDepositPageParam pageParam) {
        return CommonResult.data(financeAgentDepositService.page(pageParam));
    }

    @Operation(summary = "导出代理订金")
    @CommonLog("导出代理订金")
    @SaCheckPermission("/finance/agentDeposit/export")
    @PostMapping(value = "/finance/agentDeposit/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void export(@RequestBody FinanceAgentDepositPageParam pageParam, HttpServletResponse response) throws IOException {
        financeAgentDepositService.export(pageParam, response);
    }

    @Operation(summary = "订金申请详情")
    @SaCheckPermission("/finance/agentDeposit/detail")
    @GetMapping("/finance/agentDeposit/detail")
    public CommonResult<BizRole> detail(@Valid FinanceAgentDepositIdParam idParam) {
        return CommonResult.data(financeAgentDepositService.detail(idParam));
    }

    @Operation(summary = "确认订金到账")
    @CommonLog("确认区域代理订金到账")
    @SaCheckPermission("/finance/agentDeposit/confirm")
    @PostMapping("/finance/agentDeposit/confirm")
    public CommonResult<String> confirm(@RequestBody @Valid FinanceAgentDepositIdParam idParam) {
        financeAgentDepositService.confirm(StpLoginUserUtil.getLoginUser().getId(), idParam);
        return CommonResult.ok();
    }

    @Operation(summary = "订金退款并释放")
    @CommonLog("区域代理订金退款")
    @SaCheckPermission("/finance/agentDeposit/refund")
    @PostMapping("/finance/agentDeposit/refund")
    public CommonResult<String> refund(@RequestBody @Valid FinanceAgentDepositIdParam idParam) {
        financeAgentDepositService.refund(StpLoginUserUtil.getLoginUser().getId(), idParam);
        return CommonResult.ok();
    }
}
