/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.agentdeposit.result.FinanceAgentDepositConfigResult;
import vip.ql.finance.modular.agentdeposit.service.FinanceAgentDepositConfigService;

/**
 * 区域代理订金配置B端控制器
 * @author lyq
 */
@Tag(name = "区域代理订金配置B端控制器")
@RestController
@Validated
public class FinanceAgentDepositConfigController {

    @Resource
    private FinanceAgentDepositConfigService financeAgentDepositConfigService;

    @Operation(summary = "订金配置详情")
    @SaCheckPermission("/finance/agentDeposit/config")
    @GetMapping("/finance/agentDeposit/config")
    public CommonResult<FinanceAgentDepositConfigResult> config() {
        return CommonResult.data(financeAgentDepositConfigService.getConfig());
    }

    @Operation(summary = "保存订金配置")
    @CommonLog("保存区域代理订金配置")
    @SaCheckPermission("/finance/agentDeposit/config/save")
    @PostMapping("/finance/agentDeposit/config/save")
    public CommonResult<String> saveConfig(@RequestBody FinanceAgentDepositConfigResult config) {
        financeAgentDepositConfigService.saveConfig(config);
        return CommonResult.ok();
    }
}
