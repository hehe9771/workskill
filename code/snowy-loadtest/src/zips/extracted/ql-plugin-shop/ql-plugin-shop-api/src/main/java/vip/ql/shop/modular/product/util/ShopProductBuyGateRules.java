/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.Set;

public final class ShopProductBuyGateRules {

    public static final String NAME_DELETED = "关联商品已删除";
    public static final String MSG_SELF = "不能选择本商品";
    public static final String MSG_SAME = "前置商品和互斥商品不能相同";
    public static final String MSG_SAME_ORDER = "请先单独购买并确认收货后再下单";

    private ShopProductBuyGateRules() {
    }

    public static Long normalizeId(Long id) {
        return id == null || id <= 0 ? null : id;
    }

    public static void apply(ShopProduct product) {
        if (product == null) {
            return;
        }
        product.setRequirePurchasedProductId(normalizeId(product.getRequirePurchasedProductId()));
        product.setExcludeIfPurchasedProductId(normalizeId(product.getExcludeIfPurchasedProductId()));
        assertSave(product.getId(), product.getRequirePurchasedProductId(), product.getExcludeIfPurchasedProductId());
    }

    public static void assertSave(Long selfId, Long requireId, Long excludeId) {
        Long require = normalizeId(requireId);
        Long exclude = normalizeId(excludeId);
        if (selfId != null && (selfId.equals(require) || selfId.equals(exclude))) {
            throw new CommonException(MSG_SELF);
        }
        if (require != null && require.equals(exclude)) {
            throw new CommonException(MSG_SAME);
        }
    }

    public static String displayName(ShopProduct related) {
        if (related == null || StrUtil.isBlank(related.getProductName())) {
            return NAME_DELETED;
        }
        return related.getProductName().trim();
    }

    public static String requireMessage(String name) {
        return "请先购买并确认收货：" + fallbackName(name);
    }

    public static String excludeMessage(String name) {
        return "已购买" + fallbackName(name) + "，无法购买本商品";
    }

    public static boolean conflictsSameOrder(Set<Long> buyIds, ShopProduct product) {
        if (product == null || CollUtil.isEmpty(buyIds)) {
            return false;
        }
        Long require = normalizeId(product.getRequirePurchasedProductId());
        Long exclude = normalizeId(product.getExcludeIfPurchasedProductId());
        return (require != null && buyIds.contains(require))
                || (exclude != null && buyIds.contains(exclude));
    }

    private static String fallbackName(String name) {
        return StrUtil.blankToDefault(name, NAME_DELETED);
    }
}
