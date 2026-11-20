/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

public final class ShopProductFormHelper {

    public static final String SINGLE = "SINGLE";
    public static final String BUNDLE = "BUNDLE";
    public static final String VIRTUAL = "VIRTUAL";

    private ShopProductFormHelper() {}

    public static boolean isVirtual(String productForm) {
        return VIRTUAL.equalsIgnoreCase(StrUtil.trim(productForm));
    }

    public static boolean isVirtual(ShopProduct product) {
        return product != null && isVirtual(product.getProductForm());
    }

    public static String snapshot(String productForm) {
        if (StrUtil.isBlank(productForm)) {
            return SINGLE;
        }
        return productForm.trim().toUpperCase();
    }

    public static boolean canBeBundleComponent(String productForm) {
        String form = snapshot(productForm);
        return !BUNDLE.equals(form) && !VIRTUAL.equals(form);
    }

    public static void normalize(ShopProduct product) {
        if (product == null) {
            return;
        }
        if (StrUtil.isBlank(product.getProductForm())) {
            product.setProductForm(SINGLE);
        }
        String form = product.getProductForm().trim().toUpperCase();
        if (!StrUtil.equalsAny(form, SINGLE, BUNDLE, VIRTUAL)) {
            throw new CommonException("商品形态仅支持SINGLE、BUNDLE或VIRTUAL");
        }
        product.setProductForm(form);
        if (VIRTUAL.equals(form)) {
            if ("Y".equalsIgnoreCase(product.getAllowCloudStock())) {
                throw new CommonException("虚拟商品不能加入云仓");
            }
            product.setAllowCloudStock("N");
            product.setDeliveryMode(null);
            product.setFreightTemplateId(null);
        }
        if (product.getPerfRuleId() == null) {
            product.setPerfRuleId(null);
        }
    }
}
