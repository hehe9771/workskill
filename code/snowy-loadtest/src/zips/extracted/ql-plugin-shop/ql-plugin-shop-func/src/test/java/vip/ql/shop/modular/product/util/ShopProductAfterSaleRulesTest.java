package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShopProductAfterSaleRulesTest {

    @Test
    void blankDefaultsToYWhenNotCloud() {
        ShopProduct p = new ShopProduct();
        ShopProductAfterSaleRules.apply(p);
        assertEquals("N", p.getAllowCloudStock());
        assertEquals("Y", p.getAllowAfterSale());
    }

    @Test
    void cloudAndAfterSaleYThrows() {
        ShopProduct p = new ShopProduct();
        p.setAllowCloudStock("Y");
        p.setAllowAfterSale("Y");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductAfterSaleRules.apply(p));
        assertTrue(ex.getMessage().contains("进云仓商品不能开启售后"));
    }

    @Test
    void cloudForcesAfterSaleNWhenAfterSaleBlank() {
        ShopProduct p = new ShopProduct();
        p.setAllowCloudStock("Y");
        ShopProductAfterSaleRules.apply(p);
        assertEquals("Y", p.getAllowCloudStock());
        assertEquals("N", p.getAllowAfterSale());
    }

    @Test
    void orderSnapshotAllY() {
        ShopProduct a = new ShopProduct();
        a.setAllowAfterSale("Y");
        ShopProduct b = new ShopProduct();
        b.setAllowAfterSale("Y");
        assertEquals("Y", ShopProductAfterSaleRules.orderSnapshot(List.of(a, b)));
    }

    @Test
    void orderSnapshotAnyNOrMissingIsN() {
        ShopProduct a = new ShopProduct();
        a.setAllowAfterSale("Y");
        ShopProduct b = new ShopProduct();
        b.setAllowAfterSale("N");
        assertEquals("N", ShopProductAfterSaleRules.orderSnapshot(List.of(a, b)));
        assertEquals("N", ShopProductAfterSaleRules.orderSnapshot(Arrays.asList(a, null)));
        assertEquals("N", ShopProductAfterSaleRules.orderSnapshot(List.of()));
    }

    @Test
    void clientAllowedOnlyY() {
        assertTrue(ShopProductAfterSaleRules.clientAllowed("Y"));
        assertTrue(ShopProductAfterSaleRules.clientAllowed("y"));
        assertFalse(ShopProductAfterSaleRules.clientAllowed("N"));
        assertFalse(ShopProductAfterSaleRules.clientAllowed(null));
        assertFalse(ShopProductAfterSaleRules.clientAllowed(""));
    }

    @Test
    void blankCancelDefaultsToY() {
        ShopProduct p = new ShopProduct();
        ShopProductAfterSaleRules.apply(p);
        assertEquals("Y", p.getAllowCancel());
        assertEquals("Y", p.getAllowAfterSale());
    }

    @Test
    void illegalCancelBecomesNAndDoesNotForceAfterSale() {
        ShopProduct p = new ShopProduct();
        p.setAllowCancel("maybe");
        p.setAllowAfterSale("Y");
        ShopProductAfterSaleRules.apply(p);
        assertEquals("N", p.getAllowCancel());
        assertEquals("Y", p.getAllowAfterSale());
    }

    @Test
    void cloudDoesNotForceCancelN() {
        ShopProduct p = new ShopProduct();
        p.setAllowCloudStock("Y");
        p.setAllowCancel("Y");
        ShopProductAfterSaleRules.apply(p);
        assertEquals("Y", p.getAllowCancel());
        assertEquals("N", p.getAllowAfterSale());
    }

    @Test
    void orderSnapshotCancelNIsNEvenIfAfterSaleY() {
        ShopProduct a = new ShopProduct();
        a.setAllowAfterSale("Y");
        a.setAllowCancel("Y");
        ShopProduct b = new ShopProduct();
        b.setAllowAfterSale("Y");
        b.setAllowCancel("N");
        assertEquals("N", ShopProductAfterSaleRules.orderSnapshot(List.of(a, b)));
    }

    @Test
    void separateSnapshotsDoNotRequireEachOther() {
        ShopProduct afterSaleOnly = new ShopProduct();
        afterSaleOnly.setAllowAfterSale("Y");
        afterSaleOnly.setAllowCancel("N");
        assertEquals("Y", ShopProductAfterSaleRules.afterSaleSnapshot(List.of(afterSaleOnly)));
        assertEquals("N", ShopProductAfterSaleRules.cancelSnapshot(List.of(afterSaleOnly)));

        ShopProduct cancelOnly = new ShopProduct();
        cancelOnly.setAllowAfterSale("N");
        cancelOnly.setAllowCancel("Y");
        assertEquals("N", ShopProductAfterSaleRules.afterSaleSnapshot(List.of(cancelOnly)));
        assertEquals("Y", ShopProductAfterSaleRules.cancelSnapshot(List.of(cancelOnly)));
    }

    @Test
    void orderSnapshotBlankCancelCountsAsY() {
        ShopProduct a = new ShopProduct();
        a.setAllowAfterSale("Y");
        assertEquals("Y", ShopProductAfterSaleRules.orderSnapshot(List.of(a)));
    }
}
