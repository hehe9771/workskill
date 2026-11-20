/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillProductMapper;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillSkuMapper;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillSkuParam;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillSkuService;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 秒杀规格Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingSeckillSkuServiceImpl extends ServiceImpl<MarketingSeckillSkuMapper, MarketingSeckillSku>
        implements MarketingSeckillSkuService {

    private static final String YES = "YES";

    @Resource
    private MarketingSeckillProductMapper marketingSeckillProductMapper;

    /**
     * 覆盖保存秒杀 SKU：调用方应先清旧行再进来，salesCount 默认 0。
     */
    @Override
    public void saveSkuList(Long activityId, Long productId, List<MarketingSeckillSkuParam> skuList) {
        if (ObjectUtil.isEmpty(skuList)) {
            return;
        }
        int sort = 0;
        for (MarketingSeckillSkuParam skuParam : skuList) {
            MarketingSeckillSku sku = BeanUtil.toBean(skuParam, MarketingSeckillSku.class);
            sku.setActivityId(activityId);
            sku.setSeckillProductId(productId);
            if (ObjectUtil.isEmpty(sku.getEnabled())) {
                sku.setEnabled(YES);
            }
            if (sku.getSortCode() == null) {
                sku.setSortCode(sort++);
            }
            if (sku.getSalesCount() == null) {
                sku.setSalesCount(0);
            }
            this.save(sku);
        }
    }

    /**
     * 扣秒杀库存：SQL 条件更新失败即库存不够。扣完把商品行的库存/销量汇总回去。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deductStock(Long seckillSkuId, int quantity) {
        validateQuantity(quantity);
        if (this.baseMapper.deductStock(seckillSkuId, quantity) != 1) {
            throw new CommonException("秒杀库存不足");
        }
        MarketingSeckillSku sku = this.getById(seckillSkuId);
        syncProductStock(sku.getSeckillProductId());
    }

    /**
     * 取消订单还库存：同样走条件更新，失败说明记录已被别的路径处理。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void restoreStock(Long seckillSkuId, int quantity) {
        validateQuantity(quantity);
        if (this.baseMapper.restoreStock(seckillSkuId, quantity) != 1) {
            throw new CommonException("秒杀库存恢复失败");
        }
        MarketingSeckillSku sku = this.getById(seckillSkuId);
        syncProductStock(sku.getSeckillProductId());
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new CommonException("秒杀库存变更数量必须大于0");
        }
    }

    /** 启用中的 SKU 库存、销量加总写回秒杀商品，列表展示用。 */
    private void syncProductStock(Long seckillProductId) {
        if (ObjectUtil.isEmpty(seckillProductId)) {
            return;
        }
        List<MarketingSeckillSku> skuList = this.list(new LambdaQueryWrapper<MarketingSeckillSku>()
                .eq(MarketingSeckillSku::getSeckillProductId, seckillProductId)
                .eq(MarketingSeckillSku::getEnabled, YES));
        int totalStock = skuList.stream().mapToInt(s -> ObjectUtil.defaultIfNull(s.getStock(), 0)).sum();
        int totalSales = skuList.stream().mapToInt(s -> ObjectUtil.defaultIfNull(s.getSalesCount(), 0)).sum();
        MarketingSeckillProduct product = marketingSeckillProductMapper.selectById(seckillProductId);
        if (product != null) {
            product.setStock(totalStock);
            product.setSalesCount(totalSales);
            marketingSeckillProductMapper.updateById(product);
        }
    }
}
