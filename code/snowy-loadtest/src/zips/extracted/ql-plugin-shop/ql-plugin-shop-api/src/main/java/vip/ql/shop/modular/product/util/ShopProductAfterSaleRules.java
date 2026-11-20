/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.List;

/**
 * 商城商品售后销售Rules
 *
 * @author lyq
 */
public final class ShopProductAfterSaleRules {

    private ShopProductAfterSaleRules() {
    }

    public static void apply(ShopProduct product) {
        if (product == null) {
            return;
        }
        product.setAllowCloudStock(yn(product.getAllowCloudStock(), "N"));
        boolean afterSaleExplicitY = "Y".equalsIgnoreCase(StrUtil.trim(StrUtil.nullToEmpty(product.getAllowAfterSale())));
        if ("Y".equals(product.getAllowCloudStock()) && afterSaleExplicitY) {
            throw new CommonException("进云仓商品不能开启售后");
        }
        product.setAllowAfterSale("Y".equals(product.getAllowCloudStock()) ? "N" : yn(product.getAllowAfterSale(), "Y"));
        product.setAllowCancel(yn(product.getAllowCancel(), "Y"));
    }

    public static boolean isProductAllowed(ShopProduct product) {
        return product != null && "Y".equalsIgnoreCase(product.getAllowAfterSale());
    }

    public static boolean isCancelAllowed(ShopProduct product) {
        return product != null && "Y".equalsIgnoreCase(yn(product.getAllowCancel(), "Y"));
    }

    public static String orderSnapshot(List<ShopProduct> products) {
        if (CollUtil.isEmpty(products)) {
            return "N";
        }
        for (ShopProduct product : products) {
            if (!isProductAllowed(product) || !isCancelAllowed(product)) {
                return "N";
            }
        }
        return "Y";
    }

    /** 允许售后，与允许取消分开。空列表为 N。 */
    public static String afterSaleSnapshot(List<ShopProduct> products) {
        if (CollUtil.isEmpty(products)) {
            return "N";
        }
        for (ShopProduct product : products) {
            if (!isProductAllowed(product)) {
                return "N";
            }
        }
        return "Y";
    }

    /** 允许取消。未填按允许。空列表为 N。 */
    public static String cancelSnapshot(List<ShopProduct> products) {
        if (CollUtil.isEmpty(products)) {
            return "N";
        }
        for (ShopProduct product : products) {
            if (!isCancelAllowed(product)) {
                return "N";
            }
        }
        return "Y";
    }

    public static boolean clientAllowed(String snapshot) {
        return "Y".equalsIgnoreCase(StrUtil.blankToDefault(snapshot, "N"));
    }

    private static String yn(String value, String defaultValue) {
        if (StrUtil.isBlank(value)) {
            return defaultValue;
        }
        return "Y".equalsIgnoreCase(value.trim()) ? "Y" : "N";
    }
}
