/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.benefitadjust.controller;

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
import vip.ql.biz.modular.investment.result.BenefitAdjustOptionResult;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.benefitadjust.entity.FinanceBenefitAdjust;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustIdParam;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustPageParam;
import vip.ql.finance.modular.benefitadjust.param.FinanceBenefitAdjustParam;
import vip.ql.finance.modular.benefitadjust.service.FinanceBenefitAdjustService;
import vip.ql.finance.modular.roleaccount.result.FinanceRoleAccountSummaryResult;

import java.util.List;

/**
 * 权益调整B端控制器
 * @author lyq
 */
@Tag(name = "权益调整B端控制器")
@RestController
@Validated
public class FinanceBenefitAdjustController {

    @Resource
    private FinanceBenefitAdjustService financeBenefitAdjustService;

    @Operation(summary = "增加权益")
    @CommonLog("增加权益")
    @SaCheckPermission("/finance/benefitAdjust/add")
    @PostMapping("/finance/benefitAdjust/add")
    public CommonResult<FinanceBenefitAdjust> add(@RequestBody @Valid FinanceBenefitAdjustParam param) {
        return CommonResult.data(financeBenefitAdjustService.add(param));
    }

    @Operation(summary = "减少权益")
    @CommonLog("减少权益")
    @SaCheckPermission("/finance/benefitAdjust/deduct")
    @PostMapping("/finance/benefitAdjust/deduct")
    public CommonResult<FinanceBenefitAdjust> deduct(@RequestBody @Valid FinanceBenefitAdjustParam param) {
        return CommonResult.data(financeBenefitAdjustService.deduct(param));
    }

    @Operation(summary = "权益调整分页")
    @SaCheckPermission("/finance/benefitAdjust/page")
    @GetMapping("/finance/benefitAdjust/page")
    public CommonResult<Page<FinanceBenefitAdjust>> page(FinanceBenefitAdjustPageParam param) {
        return CommonResult.data(financeBenefitAdjustService.page(param));
    }

    @Operation(summary = "权益调整详情")
    @SaCheckPermission("/finance/benefitAdjust/detail")
    @GetMapping("/finance/benefitAdjust/detail")
    public CommonResult<FinanceBenefitAdjust> detail(@Valid FinanceBenefitAdjustIdParam param) {
        return CommonResult.data(financeBenefitAdjustService.detail(param));
    }

    @Operation(summary = "用户可用招商角色")
    @SaCheckPermission("/finance/benefitAdjust/roles")
    @GetMapping("/finance/benefitAdjust/roles")
    public CommonResult<List<FinanceRoleAccountSummaryResult>> roles(@RequestParam Long userId) {
        return CommonResult.data(financeBenefitAdjustService.roles(userId));
    }

    @Operation(summary = "角色可调权益")
    @SaCheckPermission("/finance/benefitAdjust/options")
    @GetMapping("/finance/benefitAdjust/options")
    public CommonResult<List<BenefitAdjustOptionResult>> options(@RequestParam Long roleId) {
        return CommonResult.data(financeBenefitAdjustService.options(roleId));
    }
}
