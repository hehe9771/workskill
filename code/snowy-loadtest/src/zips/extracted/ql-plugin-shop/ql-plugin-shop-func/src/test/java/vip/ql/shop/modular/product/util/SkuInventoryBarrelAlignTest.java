package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkuInventoryBarrelAlignTest {

    @Test
    void standardBarrelInventoryQtyBecomesBaseBarrelQty() {
        assertEquals(0, new BigDecimal("2").compareTo(
                SkuInventoryBarrelAlign.align("BARREL", 2, BigDecimal.ONE)));
        assertEquals(0, new BigDecimal("2").compareTo(
                SkuInventoryBarrelAlign.align(null, 2, BigDecimal.ONE)));
    }

    @Test
    void pieceQtyDoesNotOverwriteBarrelBasis() {
        assertEquals(0, new BigDecimal("16").compareTo(
                SkuInventoryBarrelAlign.align("PIECE", 2, new BigDecimal("16"))));
    }

    @Test
    void missingBarrelBasisDefaultsToOne() {
        assertEquals(0, BigDecimal.ONE.compareTo(
                SkuInventoryBarrelAlign.align("PIECE", null, null)));
    }
}
