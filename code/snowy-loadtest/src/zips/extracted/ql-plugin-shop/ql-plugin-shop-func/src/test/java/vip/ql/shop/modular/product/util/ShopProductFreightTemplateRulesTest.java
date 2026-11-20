package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopProductFreightTemplateRulesTest {

    @Test
    void virtualClearsFreight() {
        ShopProduct product = product(9L, 100L, "MALL", "VIRTUAL");
        ShopProductFreightTemplateRules.apply(product, null, null, id -> {
            throw new AssertionError("virtual should not load template");
        });
        assertNull(product.getFreightTemplateId());
        assertNull(product.getDeliveryMode());
    }

    @Test
    void nonMallClearsFreight() {
        ShopProduct product = product(9L, 100L, "SELF_PICKUP", "SINGLE");
        ShopProductFreightTemplateRules.apply(product, null, null, id -> {
            throw new AssertionError("self pickup should not load template");
        });
        assertNull(product.getFreightTemplateId());
    }

    @Test
    void mallRequiresTemplate() {
        ShopProduct product = product(9L, null, "MALL", "SINGLE");
        CommonException ex = assertThrows(CommonException.class,
                () -> ShopProductFreightTemplateRules.apply(product, null, null, id -> null));
        assertEquals("请选择运费模板", ex.getMessage());
    }

    @Test
    void rejectsOtherSupplierAndPlatformTemplate() {
        ShopProduct product = product(9L, 100L, "MALL", "SINGLE");
        CommonException other = assertThrows(CommonException.class, () -> ShopProductFreightTemplateRules.apply(
                product, null, null, id -> new ShopProductFreightTemplateRules.TemplateView(8L, "ENABLE")));
        assertEquals("请选择该供应商的运费模板", other.getMessage());

        CommonException platform = assertThrows(CommonException.class, () -> ShopProductFreightTemplateRules.apply(
                product, null, null, id -> new ShopProductFreightTemplateRules.TemplateView(null, "ENABLE")));
        assertEquals("请选择该供应商的运费模板", platform.getMessage());
    }

    @Test
    void platformProductRejectsSupplierTemplate() {
        ShopProduct product = product(null, 100L, "MALL", "SINGLE");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductFreightTemplateRules.apply(
                product, null, null, id -> new ShopProductFreightTemplateRules.TemplateView(9L, "ENABLE")));
        assertEquals("请选择平台运费模板", ex.getMessage());
    }

    @Test
    void acceptsMatchingEnabledTemplate() {
        ShopProduct supplierProduct = product(9L, 100L, "MALL,SELF_PICKUP", "SINGLE");
        ShopProductFreightTemplateRules.apply(supplierProduct, null, null,
                id -> new ShopProductFreightTemplateRules.TemplateView(9L, "ENABLE"));
        assertEquals(100L, supplierProduct.getFreightTemplateId());

        ShopProduct platformProduct = product(null, 200L, "MALL", "SINGLE");
        ShopProductFreightTemplateRules.apply(platformProduct, null, null,
                id -> new ShopProductFreightTemplateRules.TemplateView(null, "ENABLE"));
        assertEquals(200L, platformProduct.getFreightTemplateId());
    }

    @Test
    void rejectsDisabledTemplate() {
        ShopProduct product = product(9L, 100L, "MALL", "SINGLE");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductFreightTemplateRules.apply(
                product, null, null, id -> new ShopProductFreightTemplateRules.TemplateView(9L, "DISABLE")));
        assertTrue(ex.getMessage().contains("未启用"));
    }

    @Test
    void keepsLegacyTemplateWhenTemplateAndSupplierUnchanged() {
        ShopProduct product = product(9L, 100L, "MALL", "SINGLE");
        ShopProductFreightTemplateRules.apply(product, 100L, 9L, id -> {
            throw new AssertionError("unchanged binding should not load template");
        });
        assertEquals(100L, product.getFreightTemplateId());
    }

    @Test
    void supplierChangeRevalidatesEvenIfTemplateIdUnchanged() {
        ShopProduct product = product(9L, 100L, "MALL", "SINGLE");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductFreightTemplateRules.apply(
                product, 100L, null, id -> new ShopProductFreightTemplateRules.TemplateView(null, "ENABLE")));
        assertEquals("请选择该供应商的运费模板", ex.getMessage());
    }

    private static ShopProduct product(Long supplierId, Long templateId, String deliveryMode, String productForm) {
        ShopProduct product = new ShopProduct();
        product.setSupplierId(supplierId);
        product.setFreightTemplateId(templateId);
        product.setDeliveryMode(deliveryMode);
        product.setProductForm(productForm);
        return product;
    }
}
