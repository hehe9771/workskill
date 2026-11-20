/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.support;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;

import java.math.BigDecimal;

/**
 * SKU 桶换算只读查询（Mapper SELECT）。
 *
 * @author lyq
 */
public class ShopSkuBarrelQuerySupport {

    private static final BigDecimal ONE = BigDecimal.ONE;

    private final ShopProductSkuMapper shopProductSkuMapper;
    private final ShopProductMapper shopProductMapper;

    public ShopSkuBarrelQuerySupport(ShopProductSkuMapper shopProductSkuMapper, ShopProductMapper shopProductMapper) {
        this.shopProductSkuMapper = shopProductSkuMapper;
        this.shopProductMapper = shopProductMapper;
    }

    public BigDecimal toBarrels(Long skuId, int saleQty) {
        int qty = Math.max(saleQty, 0);
        if (qty == 0) {
            return BigDecimal.ZERO;
        }
        return resolveBaseBarrelQty(skuId).multiply(BigDecimal.valueOf(qty));
    }

    public BigDecimal toBarrelsByProduct(Long productId, int saleQty) {
        int qty = Math.max(saleQty, 0);
        if (qty == 0) {
            return BigDecimal.ZERO;
        }
        return resolveBaseBarrelQtyByProduct(productId).multiply(BigDecimal.valueOf(qty));
    }

    public BigDecimal resolveBaseBarrelQty(Long skuId) {
        if (skuId == null) {
            return ONE;
        }
        ShopProductSku sku = shopProductSkuMapper.selectById(skuId);
        if (sku == null) {
            return ONE;
        }
        BigDecimal fromSku = sku.getBaseBarrelQty();
        if (fromSku != null && fromSku.compareTo(BigDecimal.ZERO) > 0) {
            return fromSku;
        }
        return resolveFromProduct(sku.getProductId());
    }

    public BigDecimal resolveBaseBarrelQtyByProduct(Long productId) {
        if (productId == null) {
            return ONE;
        }
        ShopProductSku defaultSku = shopProductSkuMapper.selectOne(new LambdaQueryWrapper<ShopProductSku>()
                .eq(ShopProductSku::getProductId, productId)
                .eq(ShopProductSku::getIsDefault, "Y")
                .last("LIMIT 1"));
        if (defaultSku == null) {
            defaultSku = shopProductSkuMapper.selectOne(new LambdaQueryWrapper<ShopProductSku>()
                    .eq(ShopProductSku::getProductId, productId)
                    .orderByAsc(ShopProductSku::getSortCode)
                    .last("LIMIT 1"));
        }
        if (defaultSku != null) {
            BigDecimal fromSku = defaultSku.getBaseBarrelQty();
            if (fromSku != null && fromSku.compareTo(BigDecimal.ZERO) > 0) {
                return fromSku;
            }
        }
        return resolveFromProduct(productId);
    }

    private BigDecimal resolveFromProduct(Long productId) {
        if (productId == null) {
            return ONE;
        }
        ShopProduct product = shopProductMapper.selectById(productId);
        Integer barrels = product == null ? null : product.getBarrelsPerItem();
        int n = ObjectUtil.defaultIfNull(barrels, 1);
        return n > 0 ? BigDecimal.valueOf(n) : ONE;
    }
}
