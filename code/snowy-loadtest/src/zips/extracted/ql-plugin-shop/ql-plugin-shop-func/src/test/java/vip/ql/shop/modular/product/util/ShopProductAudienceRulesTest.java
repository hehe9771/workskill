package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.AudienceUser;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.MemberRule;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.TagConfig;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ShopProductAudienceRulesTest {

    @Test
    void noTags_everyone() {
        assertTrue(ShopProductAudienceRules.visible(List.of(), ShopProductAudienceRules.guest()));
    }

    @Test
    void displayTag_everyone() {
        assertTrue(ShopProductAudienceRules.visible(List.of(openTag()), ShopProductAudienceRules.guest()));
    }

    @Test
    void identityTag_guestHidden() {
        assertFalse(ShopProductAudienceRules.visible(List.of(providerTag()), ShopProductAudienceRules.guest()));
    }

    @Test
    void identityTag_serviceProviderVisible() {
        assertTrue(ShopProductAudienceRules.visible(List.of(providerTag()),
                user(1L, null, Set.of(), Set.of("SERVICE_PROVIDER"))));
        assertFalse(ShopProductAudienceRules.visible(List.of(providerTag()),
                user(2L, null, Set.of(), Set.of("MEMBER"))));
    }

    @Test
    void teamOnly_selfHidden_downlineVisible() {
        var team = tag(3L, "团", List.of(), List.of(new MemberRule(10L, false, false, true)));
        assertFalse(ShopProductAudienceRules.visible(List.of(team), user(10L, null, Set.of(), Set.of())));
        assertTrue(ShopProductAudienceRules.visible(List.of(team), user(20L, 10L, Set.of(10L), Set.of())));
    }

    @Test
    void selfAndDirect() {
        var all = tag(4L, "全", List.of(), List.of(new MemberRule(10L, true, true, true)));
        assertTrue(ShopProductAudienceRules.visible(List.of(all), user(10L, null, Set.of(), Set.of())));
        assertTrue(ShopProductAudienceRules.visible(List.of(all), user(21L, 10L, Set.of(), Set.of())));
    }

    @Test
    void union_openOrIdentity() {
        assertTrue(ShopProductAudienceRules.visible(List.of(openTag(), providerTag()),
                ShopProductAudienceRules.guest()));
    }

    @Test
    void memberIdentity_requiresScopeAndIdentity() {
        var rule = new MemberRule(10L, true, true, false, List.of("providerB"));
        var limited = tag(5L, "指定", List.of(), List.of(rule));
        assertFalse(ShopProductAudienceRules.visible(List.of(limited),
                user(10L, null, Set.of(), Set.of("MEMBER"))));
        assertTrue(ShopProductAudienceRules.visible(List.of(limited),
                user(10L, null, Set.of(), Set.of("SERVICE_PROVIDER"))));
        assertTrue(ShopProductAudienceRules.visible(List.of(limited),
                user(21L, 10L, Set.of(), Set.of("SERVICE_PROVIDER"))));
        assertFalse(ShopProductAudienceRules.visible(List.of(limited),
                user(21L, 10L, Set.of(), Set.of())));
        assertFalse(ShopProductAudienceRules.visible(List.of(limited),
                user(30L, 99L, Set.of(), Set.of("SERVICE_PROVIDER"))));
    }

    @Test
    void membersPresent_ignoresTagLevelIdentity() {
        var rule = new MemberRule(10L, true, false, false);
        var mixed = tag(7L, "混", List.of("providerB"), List.of(rule));
        assertFalse(ShopProductAudienceRules.visible(List.of(mixed),
                user(2L, null, Set.of(), Set.of("SERVICE_PROVIDER"))));
        assertTrue(ShopProductAudienceRules.visible(List.of(mixed),
                user(10L, null, Set.of(), Set.of())));
    }

    @Test
    void memberScopeRequired() {
        CommonException ex = assertThrows(CommonException.class,
                () -> ShopProductAudienceRules.assertMemberScope(false, false, false));
        assertEquals("请至少勾选本人、直推或团队之一", ex.getMessage());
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

    private static AudienceUser user(Long id, Long parent, Set<Long> ancestors, Set<String> tags) {
        return new AudienceUser(id, parent, ancestors, tags);
    }
}
