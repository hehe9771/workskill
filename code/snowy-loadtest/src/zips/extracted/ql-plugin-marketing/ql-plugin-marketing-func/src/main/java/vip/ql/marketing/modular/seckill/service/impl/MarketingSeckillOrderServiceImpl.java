/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillOrder;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillOrderMapper;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillOrderService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillSkuService;

import java.util.Date;
import java.util.List;

/**
 * 秒杀订单关联Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingSeckillOrderServiceImpl extends ServiceImpl<MarketingSeckillOrderMapper, MarketingSeckillOrder>
        implements MarketingSeckillOrderService {

    private static final String NO = "NO";
    private static final String YES = "YES";

    @Resource
    private MarketingSeckillSkuService marketingSeckillSkuService;

    /**
     * 下单成功后绑秒杀单：同一商城订单只记一次，stockRestored=NO 表示库存还没还。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void bindOrder(Long userId, Long orderId, Long activityId, Long seckillProductId,
                          Long seckillSkuId, Long shopSkuId, int quantity) {
        if (orderId == null) {
            return;
        }
        MarketingSeckillOrder existing = this.getOne(new LambdaQueryWrapper<MarketingSeckillOrder>()
                .eq(MarketingSeckillOrder::getOrderId, orderId)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        MarketingSeckillOrder record = new MarketingSeckillOrder();
        record.setTenantId("-1");
        record.setOrderId(orderId);
        record.setUserId(userId);
        record.setActivityId(activityId);
        record.setSeckillProductId(seckillProductId);
        record.setSeckillSkuId(seckillSkuId);
        record.setShopSkuId(shopSkuId);
        record.setQuantity(quantity);
        record.setStockRestored(NO);
        this.save(record);
    }

    /**
     * 限购：商品总限、活动日限、活动总限，已还库存的单不计入。
     */
    @Override
    public void validateBuyLimits(Long userId, MarketingSeckillActivity activity,
                                  MarketingSeckillProduct product, int quantity) {
        if (userId == null || quantity <= 0) {
            return;
        }
        int productTotalLimit = ObjectUtil.defaultIfNull(product.getTotalLimit(), 0);
        if (productTotalLimit > 0) {
            int bought = sumActiveQuantity(new LambdaQueryWrapper<MarketingSeckillOrder>()
                    .eq(MarketingSeckillOrder::getUserId, userId)
                    .eq(MarketingSeckillOrder::getSeckillProductId, product.getId()));
            if (bought + quantity > productTotalLimit) {
                throw new CommonException("超出该秒杀商品限购数量");
            }
        }
        if (activity == null) {
            return;
        }
        int activityDailyLimit = ObjectUtil.defaultIfNull(activity.getDailyBuyLimit(), 0);
        if (activityDailyLimit > 0) {
            Date now = new Date();
            int boughtToday = sumActiveQuantity(new LambdaQueryWrapper<MarketingSeckillOrder>()
                    .eq(MarketingSeckillOrder::getUserId, userId)
                    .eq(MarketingSeckillOrder::getActivityId, activity.getId())
                    .ge(MarketingSeckillOrder::getCreateTime, DateUtil.beginOfDay(now))
                    .le(MarketingSeckillOrder::getCreateTime, DateUtil.endOfDay(now)));
            if (boughtToday + quantity > activityDailyLimit) {
                throw new CommonException("超出今日活动限购数量");
            }
        }
        int activityTotalLimit = ObjectUtil.defaultIfNull(activity.getTotalBuyLimit(), 0);
        if (activityTotalLimit > 0) {
            int bought = sumActiveQuantity(new LambdaQueryWrapper<MarketingSeckillOrder>()
                    .eq(MarketingSeckillOrder::getUserId, userId)
                    .eq(MarketingSeckillOrder::getActivityId, activity.getId()));
            if (bought + quantity > activityTotalLimit) {
                throw new CommonException("超出活动总限购数量");
            }
        }
    }

    /**
     * 取消还秒杀库存：claimStockRestore 抢到才还，防止重复回补。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void restoreOnCancel(Long orderId) {
        if (orderId == null) {
            return;
        }
        MarketingSeckillOrder record = this.getOne(new LambdaQueryWrapper<MarketingSeckillOrder>()
                .eq(MarketingSeckillOrder::getOrderId, orderId)
                .last("LIMIT 1"));
        if (record == null || YES.equals(record.getStockRestored())) {
            return;
        }
        if (this.baseMapper.claimStockRestore(record.getId()) != 1) {
            return;
        }
        int quantity = ObjectUtil.defaultIfNull(record.getQuantity(), 0);
        if (quantity <= 0 || record.getSeckillSkuId() == null) {
            return;
        }
        marketingSeckillSkuService.restoreStock(record.getSeckillSkuId(), quantity);
    }

    private int sumActiveQuantity(LambdaQueryWrapper<MarketingSeckillOrder> wrapper) {
        wrapper.eq(MarketingSeckillOrder::getStockRestored, NO);
        List<MarketingSeckillOrder> records = this.list(wrapper);
        return records.stream()
                .mapToInt(item -> ObjectUtil.defaultIfNull(item.getQuantity(), 0))
                .sum();
    }
}
