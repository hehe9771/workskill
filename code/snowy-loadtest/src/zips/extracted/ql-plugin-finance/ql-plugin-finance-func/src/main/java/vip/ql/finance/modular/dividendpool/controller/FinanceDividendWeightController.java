/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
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
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendWeightConfig;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendWeightSaveParam;
import vip.ql.finance.modular.dividendpool.service.FinanceDividendWeightService;

import java.util.List;

/**
 * 分红权重配置
 *
 * @author lyq
 */
@Tag(name = "分红权重配置")
@RestController
@Validated
public class FinanceDividendWeightController {

    @Resource
    private FinanceDividendWeightService weightService;

    @Operation(summary = "分红权重配置列表")
    @SaCheckPermission("/finance/dividendWeight/list")
    @GetMapping("/finance/dividendWeight/list")
    public CommonResult<List<FinanceDividendWeightConfig>> list() {
        return CommonResult.data(weightService.listAll());
    }

    @Operation(summary = "保存分红权重配置")
    @CommonLog("保存分红权重配置")
    @SaCheckPermission("/finance/dividendWeight/save")
    @PostMapping("/finance/dividendWeight/save")
    public CommonResult<String> save(@RequestBody @Valid FinanceDividendWeightSaveParam param) {
        weightService.save(param);
        return CommonResult.ok();
    }
}
