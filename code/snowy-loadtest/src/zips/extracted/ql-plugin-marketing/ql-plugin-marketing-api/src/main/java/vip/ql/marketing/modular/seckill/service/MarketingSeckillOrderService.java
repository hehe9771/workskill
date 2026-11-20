/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillOrder;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;

/**
 * 秒杀订单关联Service
 *
 * @author lyq
 **/
public interface MarketingSeckillOrderService extends IService<MarketingSeckillOrder> {

    /** 秒杀下单成功后绑定订单与秒杀规格 */
    void bindOrder(Long userId, Long orderId, Long activityId, Long seckillProductId,
                   Long seckillSkuId, Long shopSkuId, int quantity);

    /** 校验活动/商品限购（未取消、未退款的订单计入已购数量） */
    void validateBuyLimits(Long userId, MarketingSeckillActivity activity,
                           MarketingSeckillProduct product, int quantity);

    /** 订单取消或退款成功时回滚秒杀库存（幂等，仅回滚一次） */
    void restoreOnCancel(Long orderId);
}
