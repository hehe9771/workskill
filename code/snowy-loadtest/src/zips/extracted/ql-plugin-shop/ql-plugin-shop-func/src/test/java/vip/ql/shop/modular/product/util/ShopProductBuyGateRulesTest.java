package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ShopProductBuyGateRulesTest {

    @Test
    void normalizeBlankAndNonPositiveToNull() {
        assertNull(ShopProductBuyGateRules.normalizeId(null));
        assertNull(ShopProductBuyGateRules.normalizeId(0L));
        assertNull(ShopProductBuyGateRules.normalizeId(-1L));
        assertEquals(8L, ShopProductBuyGateRules.normalizeId(8L));
    }

    @Test
    void saveRejectsSelf() {
        CommonException ex = assertThrows(CommonException.class,
                () -> ShopProductBuyGateRules.assertSave(2L, 2L, null));
        assertEquals("不能选择本商品", ex.getMessage());
        ex = assertThrows(CommonException.class,
                () -> ShopProductBuyGateRules.assertSave(2L, null, 2L));
        assertEquals("不能选择本商品", ex.getMessage());
    }

    @Test
    void saveRejectsSameRequireAndExclude() {
        CommonException ex = assertThrows(CommonException.class,
                () -> ShopProductBuyGateRules.assertSave(2L, 1L, 1L));
        assertEquals("前置商品和互斥商品不能相同", ex.getMessage());
    }

    @Test
    void saveAllowsEmptyAndDifferentIds() {
        assertDoesNotThrow(() -> ShopProductBuyGateRules.assertSave(2L, null, null));
        assertDoesNotThrow(() -> ShopProductBuyGateRules.assertSave(2L, 1L, 3L));
        ShopProduct p = new ShopProduct();
        p.setId(2L);
        p.setRequirePurchasedProductId(0L);
        ShopProductBuyGateRules.apply(p);
        assertNull(p.getRequirePurchasedProductId());
    }

    @Test
    void displayNameFallsBackWhenRelatedMissing() {
        assertEquals("关联商品已删除", ShopProductBuyGateRules.displayName(null));
        ShopProduct related = new ShopProduct();
        related.setProductName(" ");
        assertEquals("关联商品已删除", ShopProductBuyGateRules.displayName(related));
        related.setProductName("体验套餐");
        assertEquals("体验套餐", ShopProductBuyGateRules.displayName(related));
    }

    @Test
    void messagesUseFallbackName() {
        assertEquals("请先购买并确认收货：关联商品已删除",
                ShopProductBuyGateRules.requireMessage(null));
        assertEquals("已购买体验套餐，无法购买本商品",
                ShopProductBuyGateRules.excludeMessage("体验套餐"));
        assertEquals("请先单独购买并确认收货后再下单", ShopProductBuyGateRules.MSG_SAME_ORDER);
    }

    @Test
    void sameOrderConflict() {
        ShopProduct p = new ShopProduct();
        p.setRequirePurchasedProductId(1L);
        assertTrue(ShopProductBuyGateRules.conflictsSameOrder(Set.of(2L, 1L), p));
        assertFalse(ShopProductBuyGateRules.conflictsSameOrder(Set.of(2L), p));
        p.setRequirePurchasedProductId(null);
        p.setExcludeIfPurchasedProductId(1L);
        assertTrue(ShopProductBuyGateRules.conflictsSameOrder(Set.of(2L, 1L), p));
    }
}
