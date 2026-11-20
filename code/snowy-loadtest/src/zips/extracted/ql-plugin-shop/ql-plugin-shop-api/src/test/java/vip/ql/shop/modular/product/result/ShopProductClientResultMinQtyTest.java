package vip.ql.shop.modular.product.result;

import org.junit.jupiter.api.Test;
import vip.ql.shop.modular.product.entity.ShopProduct;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShopProductClientResultMinQtyTest {

    @Test
    void from_emptyMinBecomesOne() {
        ShopProduct product = new ShopProduct();
        product.setId(1L);
        assertEquals(1, ShopProductClientResult.from(product).getMinBuyQty());
    }

    @Test
    void from_keepsConfiguredMin() {
        ShopProduct product = new ShopProduct();
        product.setId(1L);
        product.setMinBuyQty(2);
        assertEquals(2, ShopProductClientResult.from(product).getMinBuyQty());
    }
}
