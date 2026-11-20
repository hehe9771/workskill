/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.points.entity.MarketingPointsSignLog;
import vip.ql.marketing.modular.points.param.MarketingPointsSignLogPageParam;
import vip.ql.marketing.modular.points.result.MarketingPointsSignStatusResult;
import vip.ql.marketing.modular.points.service.MarketingPointsSignService;

/**
 * C端积分签到
 *
 * @author lyq
 */
@Tag(name = "C端积分签到")
@RestController
@Validated
public class MarketingPointsSignClientController {

    @Resource
    private MarketingPointsSignService marketingPointsSignService;

    @Operation(summary = "签到状态")
    @SaClientCheckLogin
    @GetMapping("/marketing/points/sign/client/status")
    public CommonResult<MarketingPointsSignStatusResult> status() {
        return CommonResult.data(marketingPointsSignService.clientStatus(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @Operation(summary = "每日签到")
    @CommonLog("C端每日积分签到")
    @SaClientCheckLogin
    @PostMapping("/marketing/points/sign/client/sign")
    public CommonResult<MarketingPointsSignStatusResult> sign() {
        return CommonResult.data(marketingPointsSignService.clientSign(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @Operation(summary = "个人签到记录")
    @SaClientCheckLogin
    @GetMapping("/marketing/points/sign/client/logs")
    public CommonResult<Page<MarketingPointsSignLog>> logs(MarketingPointsSignLogPageParam param) {
        return CommonResult.data(marketingPointsSignService.clientLogs(Long.valueOf(StpClientUtil.getLoginIdAsString()), param));
    }
}
