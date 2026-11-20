package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShopProductGiftPackageRulesTest {

    @Test
    void applyRejectsGiftWithProxyPay() {
        ShopProduct p = product("BUNDLE", "Y", "Y", "N");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductGiftPackageRules.apply(p));
        assertEquals("转增套餐不能同时开启代付或代抽", ex.getMessage());
    }

    @Test
    void applyRejectsGiftWithProxyLottery() {
        ShopProduct p = product("BUNDLE", "Y", "N", "Y");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductGiftPackageRules.apply(p));
        assertEquals("转增套餐不能同时开启代付或代抽", ex.getMessage());
    }

    @Test
    void applyRejectsGiftOnNonBundle() {
        ShopProduct p = product("SINGLE", "Y", "N", "N");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductGiftPackageRules.apply(p));
        assertEquals("仅套餐商品可设为转增套餐", ex.getMessage());
    }

    @Test
    void applyNormalizesBlankToN() {
        ShopProduct p = product("BUNDLE", null, "N", "N");
        ShopProductGiftPackageRules.apply(p);
        assertEquals("N", p.getIsGiftPackage());
    }

    @Test
    void orderSnapshotAllGiftIsY() {
        ShopProduct a = product("BUNDLE", "Y", "N", "N");
        ShopProduct b = product("BUNDLE", "Y", "N", "N");
        assertEquals("Y", ShopProductGiftPackageRules.orderSnapshot(List.of(a, b)));
    }

    @Test
    void orderSnapshotMixedIsN() {
        ShopProduct a = product("BUNDLE", "Y", "N", "N");
        ShopProduct b = product("BUNDLE", "N", "N", "N");
        assertEquals("N", ShopProductGiftPackageRules.orderSnapshot(List.of(a, b)));
    }

    @Test
    void keepExistingWhenIncomingBlank() {
        assertEquals("Y", ShopProductGiftPackageRules.keepIfBlank(null, "Y"));
        assertEquals("N", ShopProductGiftPackageRules.keepIfBlank("N", "Y"));
    }

    private static ShopProduct product(String form, String gift, String proxy, String lottery) {
        ShopProduct p = new ShopProduct();
        p.setProductForm(form);
        p.setIsGiftPackage(gift);
        p.setAllowProxyPay(proxy);
        p.setProxyPayLottery(lottery);
        return p;
    }
}
