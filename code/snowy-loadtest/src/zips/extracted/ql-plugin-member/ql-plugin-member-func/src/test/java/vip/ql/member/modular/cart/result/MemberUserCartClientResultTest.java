package vip.ql.member.modular.cart.result;

import org.junit.jupiter.api.Test;
import vip.ql.member.modular.cart.entity.MemberUserCart;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MemberUserCartClientResultTest {

    @Test
    void from_copiesProductForm() {
        MemberUserCart cart = new MemberUserCart();
        cart.setId(1L);
        cart.setProductId(2L);
        cart.setSkuId(3L);
        cart.setQuantity(1);
        cart.setMinBuyQty(2);
        cart.setProductForm("VIRTUAL");
        cart.setDeliveryMode("MALL,CLOUD_STOCK");
        MemberUserCartClientResult result = MemberUserCartClientResult.from(cart);
        assertEquals("VIRTUAL", result.getProductForm());
        assertEquals("MALL,CLOUD_STOCK", result.getDeliveryMode());
        assertEquals(2, result.getMinBuyQty());
    }

    @Test
    void from_copiesSupplierAndInvalidLine() {
        MemberUserCart cart = new MemberUserCart();
        cart.setId(1L);
        cart.setSupplierId(11L);
        cart.setInvalidReason("OUT_OF_STOCK");
        cart.setInvalidMessage("「水」库存不足，剩余 1 件");
        cart.setPrice(new BigDecimal("12.50"));

        MemberUserCartClientResult result = MemberUserCartClientResult.from(cart);
        assertEquals(11L, result.getSupplierId());
        assertEquals("OUT_OF_STOCK", result.getInvalidReason());
        assertEquals("「水」库存不足，剩余 1 件", result.getInvalidMessage());
        assertEquals(new BigDecimal("12.50"), result.getPrice());
    }
}
