/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;

/**
 * 秒杀规格Mapper
 **/
public interface MarketingSeckillSkuMapper extends BaseMapper<MarketingSeckillSku> {

    @Update("""
            UPDATE marketing_seckill_sku
            SET stock = stock - #{quantity},
                sales_count = COALESCE(sales_count, 0) + #{quantity},
                update_time = NOW()
            WHERE id = #{skuId}
              AND delete_flag = 'NOT_DELETE'
              AND enabled = 'YES'
              AND stock >= #{quantity}
            """)
    int deductStock(@Param("skuId") Long skuId, @Param("quantity") int quantity);

    @Update("""
            UPDATE marketing_seckill_sku
            SET stock = COALESCE(stock, 0) + #{quantity},
                sales_count = GREATEST(COALESCE(sales_count, 0) - #{quantity}, 0),
                update_time = NOW()
            WHERE id = #{skuId}
              AND delete_flag = 'NOT_DELETE'
            """)
    int restoreStock(@Param("skuId") Long skuId, @Param("quantity") int quantity);
}
