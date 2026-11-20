package vip.ql.signin.api.support;

import org.junit.jupiter.api.Test;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacySignPackageSupportTest {

    @Test
    void legacyRuleSourceAndZeroOrderAreHistorical() {
        MemberFirstOrderSign legacy = new MemberFirstOrderSign();
        legacy.setRuleSource("LEGACY");
        legacy.setOrderId(88L);
        assertTrue(LegacySignPackageSupport.isHistorical(legacy));

        MemberFirstOrderSign legacyOne = new MemberFirstOrderSign();
        legacyOne.setRuleSource("LEGACY_1");
        legacyOne.setOrderId(88L);
        assertTrue(LegacySignPackageSupport.isHistorical(legacyOne));

        MemberFirstOrderSign orderZero = new MemberFirstOrderSign();
        orderZero.setRuleSource("PRODUCT");
        orderZero.setOrderId(0L);
        assertTrue(LegacySignPackageSupport.isHistorical(orderZero));
    }

    @Test
    void newProductOrderIsNotHistorical() {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setRuleSource("PRODUCT");
        sign.setOrderId(88L);
        assertFalse(LegacySignPackageSupport.isHistorical(sign));
        assertFalse(LegacySignPackageSupport.isHistorical(null));
    }
}
