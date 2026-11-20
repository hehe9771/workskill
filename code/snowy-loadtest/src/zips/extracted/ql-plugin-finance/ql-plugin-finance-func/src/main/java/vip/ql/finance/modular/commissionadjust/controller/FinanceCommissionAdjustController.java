/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.commissionadjust.entity.FinanceCommissionAdjust;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustIdParam;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustPageParam;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustParam;
import vip.ql.finance.modular.commissionadjust.service.FinanceCommissionAdjustService;
import vip.ql.finance.modular.roleaccount.result.FinanceRoleAccountSummaryResult;

import java.util.List;

/**
 * 佣金补扣B端控制器
 * @author lyq
 */
@Tag(name = "佣金补扣B端控制器")
@RestController
@Validated
public class FinanceCommissionAdjustController {

    @Resource
    private FinanceCommissionAdjustService financeCommissionAdjustService;

    @Operation(summary = "补佣金")
    @CommonLog("补佣金")
    @SaCheckPermission("/finance/commissionAdjust/add")
    @PostMapping("/finance/commissionAdjust/add")
    public CommonResult<FinanceCommissionAdjust> add(@RequestBody @Valid FinanceCommissionAdjustParam param) {
        return CommonResult.data(financeCommissionAdjustService.add(param));
    }

    @Operation(summary = "扣佣金")
    @CommonLog("扣佣金")
    @SaCheckPermission("/finance/commissionAdjust/deduct")
    @PostMapping("/finance/commissionAdjust/deduct")
    public CommonResult<FinanceCommissionAdjust> deduct(@RequestBody @Valid FinanceCommissionAdjustParam param) {
        return CommonResult.data(financeCommissionAdjustService.deduct(param));
    }

    @Operation(summary = "佣金补扣分页")
    @SaCheckPermission("/finance/commissionAdjust/page")
    @GetMapping("/finance/commissionAdjust/page")
    public CommonResult<Page<FinanceCommissionAdjust>> page(FinanceCommissionAdjustPageParam param) {
        return CommonResult.data(financeCommissionAdjustService.page(param));
    }

    @Operation(summary = "佣金补扣详情")
    @SaCheckPermission("/finance/commissionAdjust/detail")
    @GetMapping("/finance/commissionAdjust/detail")
    public CommonResult<FinanceCommissionAdjust> detail(@Valid FinanceCommissionAdjustIdParam param) {
        return CommonResult.data(financeCommissionAdjustService.detail(param));
    }

    @Operation(summary = "用户可用招商角色账户")
    @SaCheckPermission("/finance/commissionAdjust/roles")
    @GetMapping("/finance/commissionAdjust/roles")
    public CommonResult<List<FinanceRoleAccountSummaryResult>> roles(@RequestParam Long userId) {
        return CommonResult.data(financeCommissionAdjustService.roles(userId));
    }
}
