/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.support;

import cn.hutool.core.util.StrUtil;

public final class MemberCartLineRules {

    public static final String OK = "OK";
    public static final String OFF_SHELF = "OFF_SHELF";
    public static final String OUT_OF_STOCK = "OUT_OF_STOCK";
    public static final String SKU_DISABLED = "SKU_DISABLED";
    public static final String FIRST_EXPERIENCE = "FIRST_EXPERIENCE";

    private MemberCartLineRules() {}

    public static boolean canAdd(String scene) {
        return !"FIRST".equalsIgnoreCase(scene);
    }

    public static String invalidReason(String productStatus, String skuStatus, Integer stock,
                                        int quantity, String scene) {
        if ("FIRST".equalsIgnoreCase(scene)) {
            return FIRST_EXPERIENCE;
        }
        if (!"ON".equalsIgnoreCase(productStatus)) {
            return OFF_SHELF;
        }
        if (!StrUtil.equalsAnyIgnoreCase(skuStatus, "ENABLE", "ON")) {
            return SKU_DISABLED;
        }
        if (stock == null || stock < quantity) {
            return OUT_OF_STOCK;
        }
        return OK;
    }

    public static String message(String reason, String productName, Integer stock) {
        String name = StrUtil.blankToDefault(productName, "商品");
        if (FIRST_EXPERIENCE.equals(reason)) {
            return "首单体验商品请直接购买";
        }
        if (OFF_SHELF.equals(reason)) {
            return "「" + name + "」已下架，无法结算";
        }
        if (SKU_DISABLED.equals(reason)) {
            return "「" + name + "」规格已失效，无法结算";
        }
        if (OUT_OF_STOCK.equals(reason)) {
            int left = stock == null ? 0 : stock;
            return "「" + name + "」库存不足，剩余 " + left + " 件";
        }
        return "";
    }

    /**
     * 本次要写入购物车的件数。购物车里该商品还不够起购数时，补到起购数；已经达到后按请求件数累加。
     */
    public static int quantityToAdd(int requested, int alreadyInCart, int minBuyQty) {
        int min = minBuyQty < 1 ? 1 : minBuyQty;
        int ask = Math.max(requested, 1);
        int already = Math.max(alreadyInCart, 0);
        if (already + ask < min) {
            return min - already;
        }
        return ask;
    }

    /** 这一行还能减到的最低件数。同一商品其他规格已经占掉的数量可以抵起购数。 */
    public static int lineQuantityFloor(int minBuyQty, int siblingQty) {
        int min = minBuyQty < 1 ? 1 : minBuyQty;
        int others = Math.max(siblingQty, 0);
        return Math.max(1, min - others);
    }
}
