/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.shop.modular.product.entity.ShopProduct;

/**
 * 商品配送方式（delivery_mode）解析。
 * @author lyq
 */
public final class ShopProductDeliveryModeHelper {

    public static final String CLOUD_STOCK = "CLOUD_STOCK";

    private ShopProductDeliveryModeHelper() {}

    /** 商品仅支持云仓库存配送（无其它配送方式） */
    public static boolean isCloudStockOnly(String deliveryMode) {
        if (StrUtil.isBlank(deliveryMode)) {
            return false;
        }
        boolean hasCloud = false;
        boolean hasOther = false;
        for (String part : deliveryMode.split("[,，]")) {
            String mode = StrUtil.trim(part);
            if (StrUtil.isBlank(mode)) {
                continue;
            }
            if (CLOUD_STOCK.equals(mode)) {
                hasCloud = true;
            } else {
                hasOther = true;
            }
        }
        return hasCloud && !hasOther;
    }

    public static boolean isCloudStockOnly(ShopProduct product) {
        return product != null && isCloudStockOnly(product.getDeliveryMode());
    }

    /** 配送方式包含云仓库存（可与其他方式并存） */
    public static boolean containsCloudStock(String deliveryMode) {
        if (StrUtil.isBlank(deliveryMode)) {
            return false;
        }
        for (String part : deliveryMode.split("[,，]")) {
            if (CLOUD_STOCK.equals(StrUtil.trim(part))) {
                return true;
            }
        }
        return false;
    }

    public static boolean containsCloudStock(ShopProduct product) {
        return product != null && containsCloudStock(product.getDeliveryMode());
    }
}
