/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.api;

import vip.ql.marketing.modular.coupon.param.MarketingCouponGrantParam;

/**
 * 优惠券写操作对外 API。招商进程经 Feign 调用 ql-biz-app。
 *
 * @author lyq
 */
public interface MarketingCouponApi {

    void grant(MarketingCouponGrantParam param);

    void grantForAdjust(Long userId, Long couponId, int qty);

    void revokeUnused(Long userId, Long couponId, int qty);
}
