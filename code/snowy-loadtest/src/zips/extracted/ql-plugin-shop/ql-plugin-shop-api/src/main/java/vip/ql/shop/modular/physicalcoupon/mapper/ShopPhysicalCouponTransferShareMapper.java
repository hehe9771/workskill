/**
 * 青蓝集团3.0系统开发 **/


package vip.ql.shop.modular.physicalcoupon.mapper;



import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import org.apache.ibatis.annotations.Param;

import org.apache.ibatis.annotations.Update;

import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTransferShare;



/**
 * 商城实物券转赠分享数据访问
 */
public interface ShopPhysicalCouponTransferShareMapper extends BaseMapper<ShopPhysicalCouponTransferShare> {



    /** CAS：ENABLE → USED（领取），成功返回 1 */

    @Update("UPDATE shop_physical_coupon_transfer_share SET status='USED', accepted_user_id=#{acceptedUserId}, update_time=NOW() "

            + "WHERE id=#{id} AND status='ENABLE'")

    int claimUsed(@Param("id") Long id, @Param("acceptedUserId") Long acceptedUserId);



    /** CAS：ENABLE → CANCELLED（撤销），成功返回 1 */

    @Update("UPDATE shop_physical_coupon_transfer_share SET status='CANCELLED', update_time=NOW() "

            + "WHERE id=#{id} AND status='ENABLE'")

    int claimCancelled(@Param("id") Long id);



    /** CAS：ENABLE → EXPIRED（过期释放），成功返回 1 */

    @Update("UPDATE shop_physical_coupon_transfer_share SET status='EXPIRED', update_time=NOW() "

            + "WHERE id=#{id} AND status='ENABLE'")

    int claimExpired(@Param("id") Long id);

}


