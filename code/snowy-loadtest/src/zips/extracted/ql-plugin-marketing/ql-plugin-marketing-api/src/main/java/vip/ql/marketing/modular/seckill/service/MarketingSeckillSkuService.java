/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillSkuParam;

import java.util.List;

/**
 * 秒杀规格Service
 *
 * @author lyq
 **/
public interface MarketingSeckillSkuService extends IService<MarketingSeckillSku> {

    void saveSkuList(Long activityId, Long productId, List<MarketingSeckillSkuParam> skuList);

    /** 扣减秒杀规格库存并累加销量 */
    void deductStock(Long seckillSkuId, int quantity);

    /** 回滚秒杀规格库存 */
    void restoreStock(Long seckillSkuId, int quantity);
}
