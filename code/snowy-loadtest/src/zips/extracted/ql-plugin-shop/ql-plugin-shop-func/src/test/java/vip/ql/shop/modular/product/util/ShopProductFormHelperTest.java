package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import static org.junit.jupiter.api.Assertions.*;

class ShopProductFormHelperTest {

    @Test
    void normalize_defaultsBlankToSingle() {
        ShopProduct product = new ShopProduct();
        ShopProductFormHelper.normalize(product);
        assertEquals("SINGLE", product.getProductForm());
    }

    @Test
    void normalize_acceptsVirtual() {
        ShopProduct product = new ShopProduct();
        product.setProductForm("virtual");
        product.setAllowCloudStock("N");
        ShopProductFormHelper.normalize(product);
        assertEquals("VIRTUAL", product.getProductForm());
        assertNull(product.getDeliveryMode());
        assertNull(product.getFreightTemplateId());
    }

    @Test
    void normalize_rejectsUnknown() {
        ShopProduct product = new ShopProduct();
        product.setProductForm("CARD");
        assertThrows(CommonException.class, () -> ShopProductFormHelper.normalize(product));
    }

    @Test
    void normalize_rejectsVirtualWithCloudStock() {
        ShopProduct product = new ShopProduct();
        product.setProductForm("VIRTUAL");
        product.setAllowCloudStock("Y");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductFormHelper.normalize(product));
        assertTrue(ex.getMessage().contains("虚拟商品不能加入云仓"));
    }

    @Test
    void snapshotAndComponent() {
        assertEquals("VIRTUAL", ShopProductFormHelper.snapshot("VIRTUAL"));
        assertEquals("SINGLE", ShopProductFormHelper.snapshot(null));
        assertTrue(ShopProductFormHelper.canBeBundleComponent("SINGLE"));
        assertFalse(ShopProductFormHelper.canBeBundleComponent("BUNDLE"));
        assertFalse(ShopProductFormHelper.canBeBundleComponent("VIRTUAL"));
    }
}
