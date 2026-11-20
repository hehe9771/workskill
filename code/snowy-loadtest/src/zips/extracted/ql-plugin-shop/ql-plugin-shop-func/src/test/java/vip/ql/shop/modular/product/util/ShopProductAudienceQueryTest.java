package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.AudienceUser;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.MemberRule;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.TagConfig;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ShopProductAudienceQueryTest {

    @Test
    void filterVisible_noTags_keepsProduct() {
        ShopProduct product = product(1L);
        List<ShopProduct> out = ShopProductAudienceQuery.filterVisible(
                List.of(product), ShopProductAudienceRules.guest(), Map.of());
        assertEquals(1, out.size());
        assertTrue(out.get(0).getTagNames().isEmpty());
    }

    @Test
    void filterVisible_providerTag_guestRemoves() {
        ShopProduct product = product(2L);
        Map<Long, List<TagConfig>> configs = Map.of(2L, List.of(providerTag()));
        List<ShopProduct> out = ShopProductAudienceQuery.filterVisible(
                List.of(product), ShopProductAudienceRules.guest(), configs);
        assertTrue(out.isEmpty());
    }

    @Test
    void filterVisible_setsTagNamesForAllEnabledTags() {
        ShopProduct product = product(3L);
        Map<Long, List<TagConfig>> configs = Map.of(3L, List.of(openTag(), providerTag()));
        List<ShopProduct> out = ShopProductAudienceQuery.filterVisible(
                List.of(product), ShopProductAudienceRules.guest(), configs);
        assertEquals(1, out.size());
        assertEquals(List.of("角标", "商"), out.get(0).getTagNames());
    }

    @Test
    void assertDetailVisible_invisibleThrowsNotFound() {
        CommonException ex = assertThrows(CommonException.class,
                () -> ShopProductAudienceQuery.assertDetailVisible(
                        List.of(providerTag()), ShopProductAudienceRules.guest()));
        assertEquals("商品不存在", ex.getMessage());
    }

    private static ShopProduct product(Long id) {
        ShopProduct p = new ShopProduct();
        p.setId(id);
        return p;
    }

    private static TagConfig openTag() {
        return tag(1L, "角标", List.of(), List.of());
    }

    private static TagConfig providerTag() {
        return tag(2L, "商", List.of("providerB"), List.of());
    }

    private static TagConfig tag(Long id, String name, List<String> codes, List<MemberRule> members) {
        return new TagConfig(id, name, codes, members);
    }
}
