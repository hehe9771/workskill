package vip.ql.member.modular.cart.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberCartLineRulesTest {

    @Test
    void firstSceneCannotAdd() {
        assertFalse(MemberCartLineRules.canAdd("FIRST"));
        assertTrue(MemberCartLineRules.canAdd("REPURCHASE"));
        assertTrue(MemberCartLineRules.canAdd("STANDARD"));
    }

    @Test
    void firstSceneWinsOverShelfAndStock() {
        assertEquals(MemberCartLineRules.FIRST_EXPERIENCE,
                MemberCartLineRules.invalidReason("ON", "ENABLE", 10, 1, "FIRST"));
    }

    @Test
    void offlineAndDisabledSkuAndShortStock() {
        assertEquals(MemberCartLineRules.OFF_SHELF,
                MemberCartLineRules.invalidReason("OFF", "ENABLE", 10, 1, "STANDARD"));
        assertEquals(MemberCartLineRules.SKU_DISABLED,
                MemberCartLineRules.invalidReason("ON", "DISABLE", 10, 1, "REPURCHASE"));
        assertEquals(MemberCartLineRules.OUT_OF_STOCK,
                MemberCartLineRules.invalidReason("ON", "ON", 1, 2, "STANDARD"));
        assertEquals(MemberCartLineRules.OK,
                MemberCartLineRules.invalidReason("ON", "ENABLE", 2, 2, "STANDARD"));
    }

    @Test
    void messagesUseProductName() {
        assertEquals("首单体验商品请直接购买",
                MemberCartLineRules.message(MemberCartLineRules.FIRST_EXPERIENCE, "体验装", 3));
        assertEquals("「体验装」已下架，无法结算",
                MemberCartLineRules.message(MemberCartLineRules.OFF_SHELF, "体验装", null));
        assertEquals("「体验装」库存不足，剩余 3 件",
                MemberCartLineRules.message(MemberCartLineRules.OUT_OF_STOCK, "体验装", 3));
        assertEquals("「体验装」规格已失效，无法结算",
                MemberCartLineRules.message(MemberCartLineRules.SKU_DISABLED, "体验装", 3));
    }

    @Test
    void quantityToAddFillsUpToMinThenIncrements() {
        assertEquals(2, MemberCartLineRules.quantityToAdd(1, 0, 2));
        assertEquals(5, MemberCartLineRules.quantityToAdd(5, 0, 2));
        assertEquals(1, MemberCartLineRules.quantityToAdd(1, 2, 2));
        assertEquals(1, MemberCartLineRules.quantityToAdd(1, 1, 2));
    }

    @Test
    void lineQuantityFloorKeepsProductAtMin() {
        assertEquals(2, MemberCartLineRules.lineQuantityFloor(2, 0));
        assertEquals(1, MemberCartLineRules.lineQuantityFloor(2, 2));
        assertEquals(1, MemberCartLineRules.lineQuantityFloor(1, 0));
    }
}
