/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillOrder;

/**
 * 秒杀订单关联Mapper
 **/
public interface MarketingSeckillOrderMapper extends BaseMapper<MarketingSeckillOrder> {

    @Update("""
            UPDATE marketing_seckill_order
            SET stock_restored = 'YES', update_time = NOW()
            WHERE id = #{id}
              AND stock_restored = 'NO'
              AND delete_flag = 'NOT_DELETE'
            """)
    int claimStockRestore(@Param("id") Long id);
}
