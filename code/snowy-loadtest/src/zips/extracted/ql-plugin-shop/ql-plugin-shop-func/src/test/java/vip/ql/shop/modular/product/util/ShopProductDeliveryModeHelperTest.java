package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopProductDeliveryModeHelperTest {

    @Test
    void cloudStockOnly() {
        assertTrue(ShopProductDeliveryModeHelper.isCloudStockOnly("CLOUD_STOCK"));
        assertTrue(ShopProductDeliveryModeHelper.isCloudStockOnly(" CLOUD_STOCK , "));
        assertFalse(ShopProductDeliveryModeHelper.isCloudStockOnly("MALL,CLOUD_STOCK"));
        assertFalse(ShopProductDeliveryModeHelper.isCloudStockOnly("MALL"));
        assertFalse(ShopProductDeliveryModeHelper.isCloudStockOnly(""));
        assertFalse(ShopProductDeliveryModeHelper.isCloudStockOnly((String) null));
    }

    @Test
    void containsCloudStock() {
        assertTrue(ShopProductDeliveryModeHelper.containsCloudStock("CLOUD_STOCK"));
        assertTrue(ShopProductDeliveryModeHelper.containsCloudStock("MALL,CLOUD_STOCK"));
        assertFalse(ShopProductDeliveryModeHelper.containsCloudStock("MALL"));
        assertFalse(ShopProductDeliveryModeHelper.containsCloudStock(""));
    }
}
