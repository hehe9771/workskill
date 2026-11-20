/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.core;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.productimage.entity.ShopProductImage;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 商品展示主图补全：商品主图为空时回退默认 SKU / 商品图册
 *
 * @author lyq
 */
public final class ShopProductImageHelper {

    private ShopProductImageHelper() {
    }

    public static void fillDisplayMainImage(List<ShopProduct> products,
                                            List<ShopProductSku> defaultSkus,
                                            List<ShopProductImage> productImages) {
        if (ObjectUtil.isEmpty(products)) {
            return;
        }
        Map<Long, String> skuByProductId = ObjectUtil.defaultIfNull(defaultSkus, Collections.<ShopProductSku>emptyList())
                .stream()
                .filter(sku -> StrUtil.isNotBlank(sku.getMainImage()))
                .collect(Collectors.toMap(ShopProductSku::getProductId, ShopProductSku::getMainImage, (a, b) -> a));
        Map<Long, String> skuById = ObjectUtil.defaultIfNull(defaultSkus, Collections.<ShopProductSku>emptyList())
                .stream()
                .filter(sku -> StrUtil.isNotBlank(sku.getMainImage()))
                .collect(Collectors.toMap(ShopProductSku::getId, ShopProductSku::getMainImage, (a, b) -> a));
        Map<Long, String> imageByProductId = new HashMap<>();
        if (ObjectUtil.isNotEmpty(productImages)) {
            for (ShopProductImage image : productImages) {
                if (StrUtil.isBlank(image.getImageUrl())) {
                    continue;
                }
                imageByProductId.putIfAbsent(image.getProductId(), image.getImageUrl());
            }
        }
        for (ShopProduct product : products) {
            if (StrUtil.isNotBlank(product.getMainImage())) {
                continue;
            }
            String fromDefaultSkuId = product.getDefaultSkuId() != null
                    ? skuById.get(product.getDefaultSkuId()) : null;
            String resolved = StrUtil.firstNonBlank(
                    fromDefaultSkuId,
                    skuByProductId.get(product.getId()),
                    imageByProductId.get(product.getId())
            );
            if (StrUtil.isNotBlank(resolved)) {
                product.setMainImage(resolved);
            }
        }
    }

    public static String pickSkuMainImage(ShopProduct product, List<ShopProductSku> skuList) {
        if (product == null || ObjectUtil.isEmpty(skuList)) {
            return null;
        }
        if (product.getDefaultSkuId() != null) {
            String fromDefault = skuList.stream()
                    .filter(sku -> Objects.equals(product.getDefaultSkuId(), sku.getId()))
                    .map(ShopProductSku::getMainImage)
                    .filter(StrUtil::isNotBlank)
                    .findFirst()
                    .orElse(null);
            if (StrUtil.isNotBlank(fromDefault)) {
                return fromDefault;
            }
        }
        return skuList.stream()
                .map(ShopProductSku::getMainImage)
                .filter(StrUtil::isNotBlank)
                .findFirst()
                .orElse(null);
    }
}
