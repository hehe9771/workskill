/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productbundle.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.product.util.ShopProductFormHelper;
import vip.ql.shop.modular.productbundle.entity.ShopProductBundleItem;
import vip.ql.shop.modular.productbundle.mapper.ShopProductBundleItemMapper;
import vip.ql.shop.modular.productbundle.param.ShopProductBundleItemParam;
import vip.ql.shop.modular.productbundle.service.ShopProductBundleService;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 商城商品套餐服务实现
 *
 * @author lyq
 */
@Service
public class ShopProductBundleServiceImpl
        extends ServiceImpl<ShopProductBundleItemMapper, ShopProductBundleItem>
        implements ShopProductBundleService {

    @Resource
    private ShopProductSkuService skuService;
    @Resource
    private ShopProductMapper productMapper;

    @Override
    public List<ShopProductBundleItem> listByBundleSkuId(Long bundleSkuId) {
        return list(new LambdaQueryWrapper<ShopProductBundleItem>()
                .eq(ShopProductBundleItem::getBundleSkuId, bundleSkuId)
                .orderByAsc(ShopProductBundleItem::getSortCode));
    }

    /**
     * 整表替换组成：子 SKU 必须启用且允许入套餐，禁止套餐嵌套套餐。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replace(Long bundleProductId, List<ShopProductBundleItemParam> items) {
        remove(new LambdaQueryWrapper<ShopProductBundleItem>()
                .eq(ShopProductBundleItem::getBundleProductId, bundleProductId));
        if (CollUtil.isEmpty(items)) {
            return;
        }
        Set<Long> componentIds = new HashSet<>();
        for (ShopProductBundleItemParam param : items) {
            if (param.getComponentQuantity() == null || param.getComponentQuantity() <= 0) {
                throw new CommonException("套餐组成数量必须大于0");
            }
            if (!componentIds.add(param.getComponentSkuId())) {
                throw new CommonException("同一套餐不能重复选择SKU：{}", param.getComponentSkuId());
            }
            ShopProductSku bundleSku = skuService.getById(param.getBundleSkuId());
            ShopProductSku componentSku = skuService.getById(param.getComponentSkuId());
            if (bundleSku == null || !bundleProductId.equals(bundleSku.getProductId())) {
                throw new CommonException("套餐SKU不属于当前商品");
            }
            if (componentSku == null || !StrUtil.equalsAnyIgnoreCase(componentSku.getStatus(), "ENABLE", "ON")) {
                throw new CommonException("组成SKU未启用或不存在：{}", param.getComponentSkuId());
            }
            if (!"Y".equalsIgnoreCase(componentSku.getBundleComponentEnabled())) {
                throw new CommonException("SKU未开启允许作为套餐子商品：{}", param.getComponentSkuId());
            }
            ShopProduct componentProduct = productMapper.selectById(componentSku.getProductId());
            if (componentProduct == null || !ShopProductFormHelper.canBeBundleComponent(componentProduct.getProductForm())) {
                throw new CommonException("套餐组成不能是套餐或虚拟商品");
            }
            ShopProductBundleItem entity = new ShopProductBundleItem();
            entity.setBundleProductId(bundleProductId);
            entity.setBundleSkuId(param.getBundleSkuId());
            entity.setComponentProductId(componentSku.getProductId());
            entity.setComponentSkuId(componentSku.getId());
            entity.setComponentQuantity(param.getComponentQuantity());
            entity.setSortCode(ObjectUtil.defaultIfNull(param.getSortCode(), 100));
            save(entity);
        }
    }

    /** 只累加水商品的桶数；非水商品不计入套餐桶业绩。 */
    @Override
    public BigDecimal barrelsPerBundle(Long bundleSkuId) {
        BigDecimal result = BigDecimal.ZERO;
        for (ShopProductBundleItem item : listByBundleSkuId(bundleSkuId)) {
            ShopProductSku sku = skuService.getById(item.getComponentSkuId());
            ShopProduct product = sku == null ? null : productMapper.selectById(sku.getProductId());
            if (sku != null && product != null && "WATER".equalsIgnoreCase(product.getProductType())) {
                BigDecimal base = ObjectUtil.defaultIfNull(sku.getBaseBarrelQty(), BigDecimal.ZERO);
                result = result.add(base.multiply(BigDecimal.valueOf(item.getComponentQuantity())));
            }
        }
        return result;
    }

    /** 套餐可售 = 各组成库存 / 用量 的最小值；任一组成缺失当 0。 */
    @Override
    public int availableStock(Long bundleSkuId) {
        int result = Integer.MAX_VALUE;
        List<ShopProductBundleItem> items = listByBundleSkuId(bundleSkuId);
        if (items.isEmpty()) {
            return 0;
        }
        for (ShopProductBundleItem item : items) {
            ShopProductSku sku = skuService.getById(item.getComponentSkuId());
            if (sku == null || item.getComponentQuantity() == null || item.getComponentQuantity() <= 0) {
                return 0;
            }
            result = Math.min(result, ObjectUtil.defaultIfNull(sku.getStock(), 0) / item.getComponentQuantity());
        }
        return result == Integer.MAX_VALUE ? 0 : result;
    }
}
