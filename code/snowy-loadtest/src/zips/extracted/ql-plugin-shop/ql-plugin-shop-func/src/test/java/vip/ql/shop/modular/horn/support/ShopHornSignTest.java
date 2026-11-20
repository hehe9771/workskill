/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShopHornSignTest {

    @Test
    void passwordMatchesVendorSample() {
        String password = ShopHornSign.password("ahuang", "742c07b682cd6de9851f35b80adb61fd", 1678179459672L);
        assertEquals("823BE23EF57DBE2408BC20D09D660093", password);
    }

    @Test
    void reqIdStaysStableForTheSameOrder() {
        String first = ShopHornSign.reqId("water_horn", "1653600591", "PO-1");
        String second = ShopHornSign.reqId("water_horn", "1653600591", "PO-1");
        assertEquals(first, second);
        assertEquals(32, first.length());
    }
}
