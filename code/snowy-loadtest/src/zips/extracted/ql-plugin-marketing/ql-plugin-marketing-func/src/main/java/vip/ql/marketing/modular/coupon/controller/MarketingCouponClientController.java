/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.controller;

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
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;
import vip.ql.marketing.modular.coupon.param.*;
import vip.ql.marketing.modular.coupon.result.MarketingCouponCalcResult;
import vip.ql.marketing.modular.coupon.result.MarketingCouponClaimClientResult;
import vip.ql.marketing.modular.coupon.result.MarketingCouponUserClientResult;
import vip.ql.marketing.modular.coupon.service.MarketingCouponService;

/**
 * C端优惠券控制器
 *
 * @author lyq
 */
@Tag(name = "C端优惠券控制器")
@RestController
@Validated
public class MarketingCouponClientController {

    @Resource
    private MarketingCouponService marketingCouponService;

    @Operation(summary = "C端可领优惠券列表")
    @SaClientCheckLogin
    @GetMapping("/marketing/coupon/client/claimList")
    public CommonResult<Page<MarketingCouponClaimClientResult>> claimList(
            @Valid MarketingCouponClientClaimPageParam param) {
        Page<MarketingCoupon> source = marketingCouponService
                .clientClaimPage(Long.valueOf(StpClientUtil.getLoginIdAsString()), param);
        Page<MarketingCouponClaimClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(MarketingCouponClaimClientResult::from).toList());
        return CommonResult.data(result);
    }

    @Operation(summary = "C端领取优惠券")
    @SaClientCheckLogin
    @PostMapping("/marketing/coupon/client/receive")
    public CommonResult<Long> receive(@RequestBody @Valid MarketingCouponClientReceiveParam param) {
        return CommonResult.data(marketingCouponService.clientReceive(Long.valueOf(StpClientUtil.getLoginIdAsString()), param));
    }

    @Operation(summary = "C端我的优惠券")
    @SaClientCheckLogin
    @GetMapping("/marketing/coupon/client/myPage")
    public CommonResult<Page<MarketingCouponUserClientResult>> myPage(MarketingCouponClientMyPageParam param) {
        Page<MarketingCouponUser> source = marketingCouponService
                .clientMyPage(Long.valueOf(StpClientUtil.getLoginIdAsString()), param);
        Page<MarketingCouponUserClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(MarketingCouponUserClientResult::from).toList());
        return CommonResult.data(result);
    }

    @Operation(summary = "C端下单优惠券试算")
    @SaClientCheckLogin
    @PostMapping("/marketing/coupon/client/calcOrderDiscount")
    public CommonResult<MarketingCouponCalcResult> calcOrderDiscount(@RequestBody @Valid MarketingCouponCalcOrderParam param) {
        param.setUserId(Long.valueOf(StpClientUtil.getLoginIdAsString()));
        return CommonResult.data(marketingCouponService.calcOrderDiscount(param));
    }
}
