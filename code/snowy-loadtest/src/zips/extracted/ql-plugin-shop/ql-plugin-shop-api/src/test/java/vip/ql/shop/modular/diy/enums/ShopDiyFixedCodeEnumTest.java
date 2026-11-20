package vip.ql.shop.modular.diy.enums;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopDiyFixedCodeEnumTest {

    @Test
    void resolveClientCode_blankDefaultsToMember() {
        assertEquals(ShopDiyFixedCodeEnum.MEMBER, ShopDiyFixedCodeEnum.resolveClientCode(null));
        assertEquals(ShopDiyFixedCodeEnum.MEMBER, ShopDiyFixedCodeEnum.resolveClientCode(""));
        assertEquals(ShopDiyFixedCodeEnum.MEMBER, ShopDiyFixedCodeEnum.resolveClientCode("  "));
    }

    @Test
    void resolveClientCode_acceptsCaseAndHyphenAliases() {
        assertEquals(ShopDiyFixedCodeEnum.MEMBER, ShopDiyFixedCodeEnum.resolveClientCode(" MEMBER "));
        assertEquals(ShopDiyFixedCodeEnum.CATEGORY, ShopDiyFixedCodeEnum.resolveClientCode("Category"));
        assertEquals(ShopDiyFixedCodeEnum.PRODUCT_DETAIL, ShopDiyFixedCodeEnum.resolveClientCode("product-detail"));
    }

    @Test
    void resolveClientCode_rejectsUnknown() {
        assertThrows(CommonException.class, () -> ShopDiyFixedCodeEnum.resolveClientCode("nope"));
    }
}
