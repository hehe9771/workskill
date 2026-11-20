/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.provider;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import vip.ql.marketing.api.MarketingCouponApi;
import vip.ql.marketing.modular.coupon.param.MarketingCouponGrantParam;
import vip.ql.marketing.modular.coupon.service.MarketingCouponService;

@Service("marketingCouponApiProvider")
@Primary
public class MarketingCouponApiProvider implements MarketingCouponApi {

    @Resource
    private MarketingCouponService marketingCouponService;

    @Override
    public void grant(MarketingCouponGrantParam param) {
        marketingCouponService.grant(param);
    }

    @Override
    public void grantForAdjust(Long userId, Long couponId, int qty) {
        marketingCouponService.grantForAdjust(userId, couponId, qty);
    }

    @Override
    public void revokeUnused(Long userId, Long couponId, int qty) {
        marketingCouponService.revokeUnused(userId, couponId, qty);
    }
}
