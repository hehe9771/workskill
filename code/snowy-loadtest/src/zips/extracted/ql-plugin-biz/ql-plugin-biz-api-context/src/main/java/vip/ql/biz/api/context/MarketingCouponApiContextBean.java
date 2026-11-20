/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.biz.feign.MarketingCouponFeign;
import vip.ql.marketing.api.MarketingCouponApi;
import vip.ql.marketing.modular.coupon.param.MarketingCouponGrantParam;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "marketingCouponApiProvider")
public class MarketingCouponApiContextBean implements MarketingCouponApi {

    private final MarketingCouponFeign marketingCouponFeign;

    @Override
    public void grant(MarketingCouponGrantParam param) {
        marketingCouponFeign.grant(param);
    }

    @Override
    public void grantForAdjust(Long userId, Long couponId, int qty) {
        marketingCouponFeign.grantForAdjust(userId, couponId, qty);
    }

    @Override
    public void revokeUnused(Long userId, Long couponId, int qty) {
        marketingCouponFeign.revokeUnused(userId, couponId, qty);
    }
}
