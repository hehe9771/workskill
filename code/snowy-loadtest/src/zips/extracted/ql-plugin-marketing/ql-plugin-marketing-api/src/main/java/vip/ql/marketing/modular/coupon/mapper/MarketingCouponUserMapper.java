/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;

/**
 * 用户优惠券Mapper
 **/
public interface MarketingCouponUserMapper extends BaseMapper<MarketingCouponUser> {

    @Update("UPDATE marketing_coupon_user SET use_status='USED', use_time=NOW(), "
            + "order_id=#{orderId}, discount_amount=#{discountAmount}, update_time=NOW() "
            + "WHERE id=#{id} AND user_id=#{userId} AND use_status='UNUSED'")
    int markUsed(@Param("id") Long id, @Param("userId") Long userId,
                 @Param("orderId") Long orderId, @Param("discountAmount") BigDecimal discountAmount);

    @Update("UPDATE marketing_coupon_user SET use_status='UNUSED', use_time=NULL, "
            + "order_id=NULL, discount_amount=NULL, update_time=NOW() "
            + "WHERE id=#{id} AND user_id=#{userId} AND use_status='USED' AND order_id=#{orderId}")
    int markUnused(@Param("id") Long id, @Param("userId") Long userId, @Param("orderId") Long orderId);

    @Update("UPDATE marketing_coupon SET used_count=IFNULL(used_count,0)+1, update_time=NOW() WHERE id=#{couponId}")
    int incrUsedCount(@Param("couponId") Long couponId);

    @Update("UPDATE marketing_coupon SET used_count=IFNULL(used_count,0)-1, update_time=NOW() "
            + "WHERE id=#{couponId} AND IFNULL(used_count,0)>0")
    int decrUsedCount(@Param("couponId") Long couponId);
}
