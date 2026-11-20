package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.shop.modular.product.entity.ShopProduct;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopProductPurchaseSceneHelperTest {

    @Test
    void firstPlusRepurchaseUsesWindow() {
        ShopProduct p = new ShopProduct();
        p.setParticipateCommission("Y");
        p.setFirstExperienceEnabled("Y");
        p.setFirstAllocRuleId(1L);
        p.setRepurchaseAllocRuleId(2L);
        assertEquals("FIRST", ShopProductPurchaseSceneHelper.resolveScene(p, true));
        assertEquals("REPURCHASE", ShopProductPurchaseSceneHelper.resolveScene(p, false));
        assertTrue(ShopProductPurchaseSceneHelper.isFirstPlusRepurchase(p));
        assertFalse(ShopProductPurchaseSceneHelper.isFirstOnly(p));
        assertFalse(ShopProductPurchaseSceneHelper.isRepurchaseOnly(p));
        assertFalse(ShopProductPurchaseSceneHelper.isStandardOnly(p));
    }

    @Test
    void firstOnlyIndependentOfRepurchase() {
        ShopProduct p = new ShopProduct();
        p.setParticipateCommission("Y");
        p.setFirstExperienceEnabled("Y");
        p.setFirstAllocRuleId(1L);
        assertEquals("FIRST", ShopProductPurchaseSceneHelper.resolveScene(p, true));
        assertEquals("FIRST", ShopProductPurchaseSceneHelper.resolveScene(p, false));
        assertTrue(ShopProductPurchaseSceneHelper.isFirstOnly(p));
        assertFalse(ShopProductPurchaseSceneHelper.isFirstPlusRepurchase(p));
        assertFalse(ShopProductPurchaseSceneHelper.isRepurchaseOnly(p));
        assertFalse(ShopProductPurchaseSceneHelper.isStandardOnly(p));
    }

    @Test
    void repurchaseOnlyAlwaysRepurchase() {
        ShopProduct p = new ShopProduct();
        p.setParticipateCommission("Y");
        p.setFirstExperienceEnabled("N");
        p.setRepurchaseAllocRuleId(2L);
        assertEquals("REPURCHASE", ShopProductPurchaseSceneHelper.resolveScene(p, true));
        assertTrue(ShopProductPurchaseSceneHelper.isRepurchaseOnly(p));
        assertFalse(ShopProductPurchaseSceneHelper.isFirstPlusRepurchase(p));
        assertFalse(ShopProductPurchaseSceneHelper.isStandardOnly(p));
    }

    @Test
    void resolveOrderExperienceFlag_anyFirstLineIsExperience() {
        assertEquals("Y", ShopProductPurchaseSceneHelper.resolveOrderExperienceFlag(
                java.util.List.of("STANDARD", "FIRST")));
        assertEquals("N", ShopProductPurchaseSceneHelper.resolveOrderExperienceFlag(
                java.util.List.of("REPURCHASE", "STANDARD")));
        assertEquals("N", ShopProductPurchaseSceneHelper.resolveOrderExperienceFlag(java.util.List.of()));
        assertEquals("N", ShopProductPurchaseSceneHelper.resolveOrderExperienceFlag(null));
    }

    @Test
    void standardOnlyAndNoCommissionUseStandard() {
        ShopProduct p = new ShopProduct();
        p.setParticipateCommission("Y");
        p.setDefaultAllocRuleId(3L);
        assertEquals("STANDARD", ShopProductPurchaseSceneHelper.resolveScene(p, true));
        assertTrue(ShopProductPurchaseSceneHelper.isStandardOnly(p));
        p.setParticipateCommission("N");
        p.setDefaultAllocRuleId(null);
        assertEquals("STANDARD", ShopProductPurchaseSceneHelper.resolveScene(p, true));
        assertFalse(ShopProductPurchaseSceneHelper.isStandardOnly(p));
    }
}
