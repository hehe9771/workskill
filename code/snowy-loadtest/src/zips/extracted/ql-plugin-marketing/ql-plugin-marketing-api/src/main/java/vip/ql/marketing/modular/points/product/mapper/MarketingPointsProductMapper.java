/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;

/**
 * 积分兑换商品Mapper
 */
public interface MarketingPointsProductMapper extends BaseMapper<MarketingPointsProduct> {

    /**
     * 库存减1（条件：stock &gt; 0），同时 sold+1
     *
     * @return 影响行数，0 表示库存不足
     */
    @Update("""
            UPDATE marketing_points_product
            SET stock = stock - 1,
                sold = COALESCE(sold, 0) + 1,
                update_time = NOW()
            WHERE id = #{id}
              AND delete_flag = 'NOT_DELETE'
              AND stock > 0
            """)
    int decreaseStock(@Param("id") Long id);

    /**
     * 库存加1（取消/关单回补），同时 sold-1（不低于 0）
     *
     * @return 影响行数
     */
    @Update("""
            UPDATE marketing_points_product
            SET stock = COALESCE(stock, 0) + 1,
                sold = GREATEST(COALESCE(sold, 0) - 1, 0),
                update_time = NOW()
            WHERE id = #{id}
              AND delete_flag = 'NOT_DELETE'
            """)
    int increaseStock(@Param("id") Long id);

    /**
     * 引用模式已兑数+1（兑换库存扣商城 SKU，不维护本表 stock）
     */
    @Update("""
            UPDATE marketing_points_product
            SET sold = COALESCE(sold, 0) + 1,
                update_time = NOW()
            WHERE id = #{id}
              AND delete_flag = 'NOT_DELETE'
            """)
    int increaseSold(@Param("id") Long id);

    /**
     * 引用模式已兑数-1（取消/退款回补商城 SKU 库存，不低于 0）
     */
    @Update("""
            UPDATE marketing_points_product
            SET sold = GREATEST(COALESCE(sold, 0) - 1, 0),
                update_time = NOW()
            WHERE id = #{id}
              AND delete_flag = 'NOT_DELETE'
            """)
    int decreaseSold(@Param("id") Long id);
}
