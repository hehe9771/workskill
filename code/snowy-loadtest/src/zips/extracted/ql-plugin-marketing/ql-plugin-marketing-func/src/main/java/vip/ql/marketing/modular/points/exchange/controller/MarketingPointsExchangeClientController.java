/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.exchange.controller;

import cn.hutool.core.util.ObjectUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.points.exchange.param.MarketingPointsExchangeParam;
import vip.ql.marketing.modular.points.exchange.result.MarketingPointsExchangeCreateResult;
import vip.ql.marketing.modular.points.exchange.result.MarketingPointsExchangePreviewResult;
import vip.ql.marketing.modular.points.exchange.service.MarketingPointsExchangeService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

/**
 * C端积分兑换
 *
 * @author lyq
 */
@Tag(name = "C端积分兑换")
@RestController
@Validated
public class MarketingPointsExchangeClientController {

    @Resource
    private MarketingPointsExchangeService marketingPointsExchangeService;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Operation(summary = "兑换预览")
    @SaClientCheckLogin
    @PostMapping("/marketing/points/exchange/client/preview")
    public CommonResult<MarketingPointsExchangePreviewResult> preview(
            @RequestBody @Valid MarketingPointsExchangeParam param) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        return CommonResult.data(marketingPointsExchangeService.preview(userId, param));
    }

    @Operation(summary = "兑换下单")
    @CommonLog("C端积分兑换下单")
    @SaClientCheckLogin
    @PostMapping("/marketing/points/exchange/client/create")
    public CommonResult<MarketingPointsExchangeCreateResult> create(
            @RequestBody @Valid MarketingPointsExchangeParam param) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        return CommonResult.data(marketingPointsExchangeService.create(userId, resolveUserName(userId), param));
    }

    private String resolveUserName(Long userId) {
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        return user != null ? ObjectUtil.defaultIfBlank(user.getName(), user.getAccount()) : String.valueOf(userId);
    }
}
