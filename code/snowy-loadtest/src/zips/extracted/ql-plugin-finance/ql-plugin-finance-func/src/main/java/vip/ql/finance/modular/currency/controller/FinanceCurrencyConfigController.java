/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.param.*;
import vip.ql.finance.modular.currency.result.FinanceCurrencyAssetOptionResult;
import vip.ql.finance.modular.currency.service.FinanceCurrencyAccountService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;

import java.util.List;

/**
 * 货币配置控制器
 *
 * @author lyq
 */
@Tag(name = "货币配置控制器")
@RestController
@Validated
public class FinanceCurrencyConfigController {

    @Resource
    private FinanceCurrencyConfigService financeCurrencyConfigService;

    @Resource
    private FinanceCurrencyAccountService financeCurrencyAccountService;

    @Operation(summary = "货币配置分页")
    @SaCheckPermission("/finance/currency/config/page")
    @GetMapping("/finance/currency/config/page")
    public CommonResult<Page<FinanceCurrencyConfig>> page(FinanceCurrencyConfigPageParam pageParam) {
        return CommonResult.data(financeCurrencyConfigService.page(pageParam));
    }

    @Operation(summary = "可配置资产货币选项")
    @SaCheckPermission("/finance/currency/config/assetOptions")
    @GetMapping("/finance/currency/config/assetOptions")
    public CommonResult<List<FinanceCurrencyAssetOptionResult>> assetOptions() {
        return CommonResult.data(financeCurrencyConfigService.listAssetOptions());
    }

    @Operation(summary = "新增货币配置")
    @CommonLog("新增货币配置")
    @SaCheckPermission("/finance/currency/config/add")
    @PostMapping("/finance/currency/config/add")
    public CommonResult<String> add(@RequestBody @Valid FinanceCurrencyConfigAddParam addParam) {
        financeCurrencyConfigService.add(addParam);
        return CommonResult.ok();
    }

    @Operation(summary = "编辑货币配置")
    @CommonLog("编辑货币配置")
    @SaCheckPermission("/finance/currency/config/edit")
    @PostMapping("/finance/currency/config/edit")
    public CommonResult<String> edit(@RequestBody @Valid FinanceCurrencyConfigEditParam editParam) {
        financeCurrencyConfigService.edit(editParam);
        return CommonResult.ok();
    }

    @Operation(summary = "删除货币配置")
    @CommonLog("删除货币配置")
    @SaCheckPermission("/finance/currency/config/delete")
    @PostMapping("/finance/currency/config/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                               List<FinanceCurrencyConfigIdParam> idParamList) {
        financeCurrencyConfigService.delete(idParamList);
        return CommonResult.ok();
    }

    @Operation(summary = "货币配置详情")
    @SaCheckPermission("/finance/currency/config/detail")
    @GetMapping("/finance/currency/config/detail")
    public CommonResult<FinanceCurrencyConfig> detail(@Valid FinanceCurrencyConfigIdParam idParam) {
        return CommonResult.data(financeCurrencyConfigService.detail(idParam));
    }

    @Operation(summary = "调整用户货币余额")
    @CommonLog("调整用户货币余额")
    @SaCheckPermission("/finance/currency/account/adjust")
    @PostMapping("/finance/currency/account/adjust")
    public CommonResult<String> adjust(@RequestBody @Valid FinanceCurrencyAccountAdjustParam adjustParam) {
        financeCurrencyAccountService.adjust(adjustParam);
        return CommonResult.ok();
    }
}
