package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShopProductQtyRulesTest {

    @Test
    void emptyMin_isOne() {
        assertEquals(1, ShopProductQtyRules.minQty(null));
        assertEquals(1, ShopProductQtyRules.minQty(0));
        assertEquals(3, ShopProductQtyRules.minQty(3));
    }

    @Test
    void emptyMax_unlimited() {
        assertNull(ShopProductQtyRules.maxQty(null));
        assertNull(ShopProductQtyRules.maxQty(0));
        assertEquals(2, ShopProductQtyRules.maxQty(2));
    }

    @Test
    void save_minGreaterMax_throws() {
        CommonException ex = assertThrows(CommonException.class,
                () -> ShopProductQtyRules.assertSave(3, 2));
        assertEquals("起购数量不能大于限购数量", ex.getMessage());
    }

    @Test
    void save_equal_ok() {
        ShopProductQtyRules.assertSave(2, 2);
    }

    @Test
    void save_empty_ok() {
        ShopProductQtyRules.assertSave(null, null);
    }

    @Test
    void order_belowMin() {
        CommonException ex = assertThrows(CommonException.class,
                () -> ShopProductQtyRules.assertOrderQty(3, null, 2, 0));
        assertEquals("本商品每次至少购买3件", ex.getMessage());
    }

    @Test
    void order_crossSku_sumOk() {
        ShopProductQtyRules.assertOrderQty(3, null, 3, 0);
    }

    @Test
    void order_overMax_includesOccupied() {
        CommonException ex = assertThrows(CommonException.class,
                () -> ShopProductQtyRules.assertOrderQty(1, 2, 2, 1));
        assertEquals("本商品每人限购2件", ex.getMessage());
    }

    @Test
    void order_maxRemainOne() {
        ShopProductQtyRules.assertOrderQty(1, 2, 1, 1);
    }

    @Test
    void qtyChangeRemarks_emptyToValue() {
        assertEquals(List.of("起购 空→2"),
                ShopProductQtyRules.buildQtyChangeRemarks(null, 2, null, null));
    }

    @Test
    void qtyChangeRemarks_valueToEmpty_andUnchangedSkipped() {
        assertEquals(List.of("限购 10→空"),
                ShopProductQtyRules.buildQtyChangeRemarks(2, 2, 10, null));
    }
}
