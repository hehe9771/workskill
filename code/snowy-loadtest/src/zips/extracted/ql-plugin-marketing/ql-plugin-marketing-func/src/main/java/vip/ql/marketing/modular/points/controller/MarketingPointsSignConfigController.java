/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.controller;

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
import vip.ql.marketing.modular.points.entity.MarketingPointsSignConfig;
import vip.ql.marketing.modular.points.entity.MarketingPointsSignLog;
import vip.ql.marketing.modular.points.param.MarketingPointsSignConfigSaveParam;
import vip.ql.marketing.modular.points.param.MarketingPointsSignLogPageParam;
import vip.ql.marketing.modular.points.service.MarketingPointsSignService;

/**
 * 积分签到配置
 *
 * @author lyq
 */
@Tag(name = "积分签到配置")
@RestController
@Validated
public class MarketingPointsSignConfigController {

    @Resource
    private MarketingPointsSignService marketingPointsSignService;

    @Operation(summary = "签到配置详情")
    @SaCheckPermission("/marketing/points/sign/config/detail")
    @GetMapping("/marketing/points/sign/config/detail")
    public CommonResult<MarketingPointsSignConfig> detail() {
        return CommonResult.data(marketingPointsSignService.detail());
    }

    @Operation(summary = "保存签到配置")
    @CommonLog("保存积分签到配置")
    @SaCheckPermission("/marketing/points/sign/config/save")
    @PostMapping("/marketing/points/sign/config/save")
    public CommonResult<String> save(@RequestBody @Valid MarketingPointsSignConfigSaveParam param) {
        marketingPointsSignService.save(param);
        return CommonResult.ok();
    }

    @Operation(summary = "签到流水分页")
    @SaCheckPermission("/marketing/points/sign/log/page")
    @GetMapping("/marketing/points/sign/log/page")
    public CommonResult<Page<MarketingPointsSignLog>> logPage(MarketingPointsSignLogPageParam param) {
        return CommonResult.data(marketingPointsSignService.logPage(param));
    }
}
