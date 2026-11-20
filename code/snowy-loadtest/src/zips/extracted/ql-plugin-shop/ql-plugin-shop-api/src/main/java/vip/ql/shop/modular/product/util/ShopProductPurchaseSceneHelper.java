/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.shop.modular.product.entity.ShopProduct;

/**
 * 商品购买场景解析：首单体验 / 仅复购 / 仅标准。
 * 首单体验与复购相互独立，开启首单体验不必配置复购。
 *
 * @author lyq
 */
public final class ShopProductPurchaseSceneHelper {

    public static final String FIRST = "FIRST";
    public static final String REPURCHASE = "REPURCHASE";
    public static final String STANDARD = "STANDARD";

    private ShopProductPurchaseSceneHelper() {}

    /**
     * 解析购买场景。
     *
     * @param withinFirstWindow 仅当开启首单体验时有意义：仍在体验次数窗口内则为 true
     */
    public static String resolveScene(ShopProduct product, boolean withinFirstWindow) {
        if (product == null || !"Y".equalsIgnoreCase(product.getParticipateCommission())) {
            return STANDARD;
        }
        if (isFirstExperienceEnabled(product)) {
            if (withinFirstWindow) {
                return FIRST;
            }
            // 体验用尽后：仅当配置了复购规则才走复购；否则仍标 FIRST，由下单校验拦截
            return product.getRepurchaseAllocRuleId() != null ? REPURCHASE : FIRST;
        }
        if (product.getRepurchaseAllocRuleId() != null
                && product.getDefaultAllocRuleId() == null) {
            return REPURCHASE;
        }
        return STANDARD;
    }

    /** 是否开启首单体验（与是否配置复购无关） */
    public static boolean isFirstExperienceEnabled(ShopProduct product) {
        return product != null
                && "Y".equalsIgnoreCase(product.getParticipateCommission())
                && "Y".equalsIgnoreCase(product.getFirstExperienceEnabled());
    }

    /** 仅首单体验：开了体验且未绑复购规则 */
    public static boolean isFirstOnly(ShopProduct product) {
        return isFirstExperienceEnabled(product)
                && product.getRepurchaseAllocRuleId() == null;
    }

    /** 首单体验 + 复购双规则模式 */
    public static boolean isFirstPlusRepurchase(ShopProduct product) {
        return isFirstExperienceEnabled(product)
                && product.getRepurchaseAllocRuleId() != null;
    }

    /** 仅复购：未开首单体验，且只绑复购规则 */
    public static boolean isRepurchaseOnly(ShopProduct product) {
        return product != null
                && "Y".equalsIgnoreCase(product.getParticipateCommission())
                && !isFirstExperienceEnabled(product)
                && product.getRepurchaseAllocRuleId() != null
                && product.getDefaultAllocRuleId() == null;
    }

    /** 仅标准：参与分佣且非首单（含仅首单/首单+复购）、非仅复购 */
    public static boolean isStandardOnly(ShopProduct product) {
        return product != null
                && "Y".equalsIgnoreCase(product.getParticipateCommission())
                && !isFirstExperienceEnabled(product)
                && !isRepurchaseOnly(product);
    }

    /** 订单是否体验首单：任一商品行为 FIRST 即为 Y。 */
    public static String resolveOrderExperienceFlag(Iterable<String> stockScenes) {
        if (stockScenes == null) {
            return "N";
        }
        for (String scene : stockScenes) {
            if (FIRST.equalsIgnoreCase(scene)) {
                return "Y";
            }
        }
        return "N";
    }
}
