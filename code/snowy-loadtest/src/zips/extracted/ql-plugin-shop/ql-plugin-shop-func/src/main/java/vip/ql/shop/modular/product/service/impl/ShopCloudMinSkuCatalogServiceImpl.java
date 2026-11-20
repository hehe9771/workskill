/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.product.service.ShopCloudMinSkuCatalogService;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 云仓最小 SKU 商品目录
 * @author lyq
 */
@Service
public class ShopCloudMinSkuCatalogServiceImpl implements ShopCloudMinSkuCatalogService {

    @Resource
    private ShopProductMapper productMapper;

    @Resource
    private ShopProductSkuMapper skuMapper;

    /**
     * 云仓最小 SKU 目录：上架且允许云仓，且至少有一个 SKU 开了「可作套餐组成」。
     */
    @Override
    public List<ShopProduct> listCloudMinSkuProducts() {
        List<ShopProduct> candidates = productMapper.selectList(new LambdaQueryWrapper<ShopProduct>()
                .eq(ShopProduct::getAllowCloudStock, "Y")
                .eq(ShopProduct::getStatus, "ON"));
        if (candidates.isEmpty()) {
            return List.of();
        }
        Set<Long> productIds = candidates.stream().map(ShopProduct::getId).collect(Collectors.toSet());
        List<ShopProductSku> skus = skuMapper.selectList(new LambdaQueryWrapper<ShopProductSku>()
                .in(ShopProductSku::getProductId, productIds)
                .eq(ShopProductSku::getBundleComponentEnabled, "Y"));
        Set<Long> ok = skus.stream().map(ShopProductSku::getProductId).collect(Collectors.toSet());
        return candidates.stream().filter(p -> ok.contains(p.getId())).toList();
    }
}
