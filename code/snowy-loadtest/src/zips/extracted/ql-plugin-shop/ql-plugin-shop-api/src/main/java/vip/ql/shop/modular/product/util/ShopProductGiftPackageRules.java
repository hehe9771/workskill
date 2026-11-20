/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.List;

public final class ShopProductGiftPackageRules {

    private ShopProductGiftPackageRules() {
    }

    public static void apply(ShopProduct product) {
        if (product == null) {
            return;
        }
        String gift = yn(product.getIsGiftPackage());
        if ("Y".equals(gift) && !"BUNDLE".equalsIgnoreCase(product.getProductForm())) {
            throw new CommonException("仅套餐商品可设为转增套餐");
        }
        if ("Y".equals(gift) && ("Y".equalsIgnoreCase(product.getAllowProxyPay())
                || "Y".equalsIgnoreCase(product.getProxyPayLottery()))) {
            throw new CommonException("转增套餐不能同时开启代付或代抽");
        }
        product.setIsGiftPackage("Y".equals(gift) ? "Y" : "N");
    }

    public static boolean isGift(ShopProduct product) {
        return product != null && "Y".equalsIgnoreCase(product.getIsGiftPackage());
    }

    public static String orderSnapshot(List<ShopProduct> products) {
        if (CollUtil.isEmpty(products)) {
            return "N";
        }
        for (ShopProduct product : products) {
            if (!isGift(product)) {
                return "N";
            }
        }
        return "Y";
    }

    public static String keepIfBlank(String incoming, String existing) {
        return StrUtil.isBlank(incoming) ? yn(existing) : yn(incoming);
    }

    public static String yn(String value) {
        return "Y".equalsIgnoreCase(StrUtil.trim(value)) ? "Y" : "N";
    }
}
