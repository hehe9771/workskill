/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponHolding;

/**
 * 实物券持仓 Mapper
 */
public interface ShopPhysicalCouponHoldingMapper extends BaseMapper<ShopPhysicalCouponHolding> {

    @Update("UPDATE shop_physical_coupon_holding SET quantity = quantity + #{qty}, update_time = NOW() " +
            "WHERE id = #{id} AND delete_flag = 'NOT_DELETE'")
    int creditQty(@Param("id") Long id, @Param("qty") int qty);

    @Update("UPDATE shop_physical_coupon_holding SET quantity = quantity - #{qty}, update_time = NOW() " +
            "WHERE id = #{id} AND delete_flag = 'NOT_DELETE' AND quantity >= #{qty}")
    int debitQty(@Param("id") Long id, @Param("qty") int qty);
}
