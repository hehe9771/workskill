package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopMallHomeProductRulesTest {

    @Test
    void hidesServicerIdentityPackage() {
        String params = "{\"beneficiaryCode\":\"providerB\",\"mode\":\"SERVICER_DRAFT\"}";
        assertTrue(ShopMallHomeProductRules.hideFromMall("GIFT_IDENTITY", params));
    }

    @Test
    void hidesServicerDraftWhenBeneficiaryMissing() {
        assertTrue(ShopMallHomeProductRules.hideFromMall("GIFT_IDENTITY", "{\"mode\":\"SERVICER_DRAFT\"}"));
    }

    @Test
    void keepsOtherIdentityGifts() {
        assertFalse(ShopMallHomeProductRules.hideFromMall("GIFT_IDENTITY", "{\"mode\":\"PROMOTER\",\"beneficiaryCode\":\"providerB\"}"));
        assertFalse(ShopMallHomeProductRules.hideFromMall("GIFT_IDENTITY", "{\"mode\":\"SERVICER_DRAFT\",\"beneficiaryCode\":\"leader\"}"));
        assertFalse(ShopMallHomeProductRules.hideFromMall("QUOTA_PROMOTER", "{\"quota\":50}"));
    }

    @Test
    void hidesCustomerAcquisitionPackages() {
        assertTrue(ShopMallHomeProductRules.hideFromMall("CUSTOMER_ACQUISITION", "{\"quota\":10}"));
        assertTrue(ShopMallHomeProductRules.hideFromMall("CUSTOMER_ACQUISITION", null));
    }
}
