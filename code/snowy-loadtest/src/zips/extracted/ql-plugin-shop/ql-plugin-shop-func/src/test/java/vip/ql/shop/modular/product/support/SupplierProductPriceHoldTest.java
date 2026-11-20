package vip.ql.shop.modular.product.support;

import org.junit.jupiter.api.Test;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupplierProductPriceHoldTest {

    @Test
    void shouldHold_liveOrExistingSnapshot() {
        assertTrue(SupplierProductPriceHold.shouldHold("ON", null));
        assertTrue(SupplierProductPriceHold.shouldHold("OFF", null));
        assertTrue(SupplierProductPriceHold.shouldHold("DRAFT", "{\"product\":{}}"));
        assertFalse(SupplierProductPriceHold.shouldHold("DRAFT", null));
        assertFalse(SupplierProductPriceHold.shouldHold("AUDIT_REJECTED", " "));
    }

    @Test
    void restore_putsSubmittedPriceBackAndKeepsUnknownSkuOffSale() {
        ShopProductSku live = sku(11L, "19.90", 8);
        ShopProduct product = new ShopProduct();
        product.setFirstPrice(new BigDecimal("19.90"));
        product.setStock(8);
        String liveSnapshot = SupplierProductPriceHold.capture(List.of(live), product);

        ShopProductSku edited = sku(11L, "29.90", 3);
        ShopProductSku added = sku(12L, "15.00", 6);
        ShopProduct submitted = new ShopProduct();
        submitted.setFirstPrice(new BigDecimal("29.90"));
        submitted.setStock(9);
        String pending = SupplierProductPriceHold.capture(List.of(edited, added), submitted);

        SupplierProductPriceHold.restore(List.of(edited, added), submitted, liveSnapshot);
        assertEquals(0, new BigDecimal("19.90").compareTo(edited.getFirstPrice()));
        assertEquals(8, edited.getStock());
        assertEquals(0, added.getStock());
        assertNull(added.getFirstPrice());
        assertEquals(0, new BigDecimal("19.90").compareTo(submitted.getFirstPrice()));
        assertEquals(8, submitted.getStock());

        SupplierProductPriceHold.restore(List.of(edited, added), submitted, pending);
        assertEquals(0, new BigDecimal("29.90").compareTo(edited.getFirstPrice()));
        assertEquals(3, edited.getStock());
        assertEquals(0, new BigDecimal("15.00").compareTo(added.getFirstPrice()));
        assertEquals(6, added.getStock());
        assertEquals(0, new BigDecimal("29.90").compareTo(submitted.getFirstPrice()));
        assertEquals(9, submitted.getStock());
    }

    private static ShopProductSku sku(Long id, String price, int stock) {
        ShopProductSku sku = new ShopProductSku();
        sku.setId(id);
        sku.setFirstPrice(new BigDecimal(price));
        sku.setStock(stock);
        sku.setFirstStock(stock);
        sku.setStandardStock(0);
        sku.setRepurchaseStock(0);
        return sku;
    }
}
