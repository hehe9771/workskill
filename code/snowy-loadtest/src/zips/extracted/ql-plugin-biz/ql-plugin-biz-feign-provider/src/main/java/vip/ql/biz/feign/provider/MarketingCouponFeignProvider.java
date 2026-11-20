/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.feign.MarketingCouponFeign;
import vip.ql.marketing.api.MarketingCouponApi;
import vip.ql.marketing.modular.coupon.param.MarketingCouponGrantParam;

/**
 * 优惠券写操作 Feign 服务端（部署于 ql-biz-app）。
 */
@RestController
public class MarketingCouponFeignProvider implements MarketingCouponFeign {

    @Resource(name = "marketingCouponApiProvider")
    private MarketingCouponApi marketingCouponApi;

    @Override
    public void grant(MarketingCouponGrantParam param) {
        marketingCouponApi.grant(param);
    }

    @Override
    public void grantForAdjust(Long userId, Long couponId, int qty) {
        marketingCouponApi.grantForAdjust(userId, couponId, qty);
    }

    @Override
    public void revokeUnused(Long userId, Long couponId, int qty) {
        marketingCouponApi.revokeUnused(userId, couponId, qty);
    }
}
