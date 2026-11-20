/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;
import vip.ql.marketing.modular.coupon.param.*;
import vip.ql.marketing.modular.coupon.result.MarketingCouponCalcResult;

import java.util.List;

/**
 * 优惠券Service
 *
 * @author lyq
 **/
public interface MarketingCouponService extends IService<MarketingCoupon> {

    Page<MarketingCoupon> page(MarketingCouponPageParam param);

    void add(MarketingCouponAddParam param);

    void edit(MarketingCouponEditParam param);

    void delete(List<MarketingCouponIdParam> paramList);

    MarketingCoupon detail(MarketingCouponIdParam param);

    void copy(MarketingCouponIdParam param);

    void changeStatus(MarketingCouponChangeStatusParam param);

    Page<MarketingCouponUser> receiveRecordPage(MarketingCouponReceiveRecordPageParam param);

    void grant(MarketingCouponGrantParam param);

    MarketingCouponCalcResult calcOrderDiscount(MarketingCouponCalcOrderParam param);

    MarketingCouponCalcResult useCoupon(MarketingCouponUseParam param);

    MarketingCoupon queryEntity(Long id);

    Page<MarketingCoupon> clientClaimPage(Long userId, MarketingCouponClientClaimPageParam param);

    Long clientReceive(Long userId, MarketingCouponClientReceiveParam param);

    Page<MarketingCouponUser> clientMyPage(Long userId, MarketingCouponClientMyPageParam param);

    void restoreCoupon(Long userId, Long couponUserId);

    int countUnused(Long userId, Long couponId);

    void revokeUnused(Long userId, Long couponId, int qty);

    void grantForAdjust(Long userId, Long couponId, int qty);
}
