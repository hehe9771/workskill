/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.marketing.api.MarketingCouponApi;
import vip.ql.marketing.modular.coupon.param.MarketingCouponGrantParam;

@FeignClient(name = FeignConstant.BIZ_APP, contextId = "MarketingCouponFeign", primary = false)
public interface MarketingCouponFeign extends MarketingCouponApi {

    @Override
    @PostMapping("/feign/biz/marketingCoupon/grant")
    void grant(@RequestBody(required = false) MarketingCouponGrantParam param);

    @Override
    @PostMapping("/feign/biz/marketingCoupon/grantForAdjust")
    void grantForAdjust(@RequestParam(value = "userId", required = false) Long userId,
                        @RequestParam(value = "couponId", required = false) Long couponId,
                        @RequestParam("qty") int qty);

    @Override
    @PostMapping("/feign/biz/marketingCoupon/revokeUnused")
    void revokeUnused(@RequestParam(value = "userId", required = false) Long userId,
                      @RequestParam(value = "couponId", required = false) Long couponId,
                      @RequestParam("qty") int qty);
}
