/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ShopProductQtyRules {

    public static final String MSG_MIN = "本商品每次至少购买{}件";
    public static final String MSG_MAX = "本商品每人限购{}件";
    public static final String MSG_SAVE = "起购数量不能大于限购数量";

    private ShopProductQtyRules() {
    }

    public static int minQty(Integer minBuyQty) {
        return minBuyQty == null || minBuyQty < 1 ? 1 : minBuyQty;
    }

    public static Integer maxQty(Integer maxBuyQty) {
        return maxBuyQty == null || maxBuyQty < 1 ? null : maxBuyQty;
    }

    public static void apply(ShopProduct product) {
        if (product == null) {
            return;
        }
        product.setMinBuyQty(normalize(product.getMinBuyQty()));
        product.setMaxBuyQty(normalize(product.getMaxBuyQty()));
        assertSave(product.getMinBuyQty(), product.getMaxBuyQty());
    }

    public static void assertSave(Integer minBuyQty, Integer maxBuyQty) {
        Integer min = normalize(minBuyQty);
        Integer max = normalize(maxBuyQty);
        if (min != null && max != null && min > max) {
            throw new CommonException(MSG_SAVE);
        }
    }

    public static void assertOrderQty(Integer minBuyQty, Integer maxBuyQty, int thisOrderQty, int occupied) {
        int min = minQty(minBuyQty);
        if (thisOrderQty < min) {
            throw new CommonException(MSG_MIN, min);
        }
        Integer max = maxQty(maxBuyQty);
        if (max != null && occupied + thisOrderQty > max) {
            throw new CommonException(MSG_MAX, max);
        }
    }

    private static Integer normalize(Integer value) {
        return value == null || value < 1 ? null : value;
    }

    /** 变更日志展示：空或未设置记为「空」。 */
    public static String formatAuditQty(Integer qty) {
        return qty == null ? "空" : String.valueOf(qty);
    }

    /** 起购/限购变更备注，无变化返回空列表。 */
    public static List<String> buildQtyChangeRemarks(Integer beforeMin, Integer afterMin,
                                                     Integer beforeMax, Integer afterMax) {
        List<String> changes = new ArrayList<>();
        appendQtyAuditChange(changes, "起购", beforeMin, afterMin);
        appendQtyAuditChange(changes, "限购", beforeMax, afterMax);
        return changes;
    }

    private static void appendQtyAuditChange(List<String> changes, String label, Integer before, Integer after) {
        if (Objects.equals(before, after)) {
            return;
        }
        changes.add(label + " " + formatAuditQty(before) + "→" + formatAuditQty(after));
    }
}
