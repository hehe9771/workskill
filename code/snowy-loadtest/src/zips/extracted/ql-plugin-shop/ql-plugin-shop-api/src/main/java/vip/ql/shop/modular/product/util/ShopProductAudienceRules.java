/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.member.api.result.MemberProfileSnapshot;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class ShopProductAudienceRules {

    public static final String MSG_MEMBER_SCOPE = "请至少勾选本人、直推或团队之一";

    public record AudienceUser(Long userId, Long parentUserId, Set<Long> ancestorUserIds, Set<String> identityTags) {
    }

    public record MemberRule(Long userId, boolean seeSelf, boolean seeDirect, boolean seeTeam, List<String> identityCodes) {
        public MemberRule {
            identityCodes = identityCodes == null ? List.of() : List.copyOf(identityCodes);
        }

        public MemberRule(Long userId, boolean seeSelf, boolean seeDirect, boolean seeTeam) {
            this(userId, seeSelf, seeDirect, seeTeam, List.of());
        }
    }

    public record TagConfig(Long tagId, String tagName, List<String> identityCodes, List<MemberRule> members) {
    }

    private ShopProductAudienceRules() {
    }

    public static AudienceUser guest() {
        return new AudienceUser(null, null, Set.of(), Set.of());
    }

    public static Set<String> identityTagsOf(MemberProfileSnapshot snapshot) {
        if (snapshot == null) {
            return Set.of();
        }
        Set<String> tags = new LinkedHashSet<>();
        if (StrUtil.isNotBlank(snapshot.getIdentityTag())) {
            tags.add(snapshot.getIdentityTag().trim());
        }
        if (StrUtil.isNotBlank(snapshot.getSpecialIdentity())) {
            tags.add(snapshot.getSpecialIdentity().trim());
        }
        collectRoleCodes(snapshot.getRoleCodesJson(), tags);
        return tags.isEmpty() ? Set.of() : Collections.unmodifiableSet(tags);
    }

    public static boolean visible(List<TagConfig> enabledTags, AudienceUser user) {
        if (CollUtil.isEmpty(enabledTags)) {
            return true;
        }
        AudienceUser audience = user != null ? user : guest();
        for (TagConfig tag : enabledTags) {
            if (tagMatches(tag, audience)) {
                return true;
            }
        }
        return false;
    }

    public static List<String> tagNames(List<TagConfig> enabledTags) {
        if (CollUtil.isEmpty(enabledTags)) {
            return List.of();
        }
        return enabledTags.stream()
                .map(TagConfig::tagName)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
    }

    public static void assertMemberScope(boolean seeSelf, boolean seeDirect, boolean seeTeam) {
        if (!seeSelf && !seeDirect && !seeTeam) {
            throw new CommonException(MSG_MEMBER_SCOPE);
        }
    }

    private static boolean tagMatches(TagConfig tag, AudienceUser user) {
        if (CollUtil.isEmpty(tag.members())) {
            if (CollUtil.isEmpty(tag.identityCodes())) {
                return true;
            }
            return identityMatches(tag.identityCodes(), user.identityTags());
        }
        for (MemberRule rule : tag.members()) {
            if (memberMatches(rule, user) && identityAllows(rule.identityCodes(), user.identityTags())) {
                return true;
            }
        }
        return false;
    }

    /** 行上不选身份表示不限；选了则观众身份必须命中。 */
    private static boolean identityAllows(List<String> identityCodes, Set<String> userTags) {
        if (CollUtil.isEmpty(identityCodes)) {
            return true;
        }
        return identityMatches(identityCodes, userTags);
    }

    private static boolean identityMatches(List<String> identityCodes, Set<String> userTags) {
        if (CollUtil.isEmpty(identityCodes) || CollUtil.isEmpty(userTags)) {
            return false;
        }
        Set<String> allowed = PurchaseEligibilityHelper.resolveAllowedIdentityTags(String.join(",", identityCodes));
        if (allowed.isEmpty()) {
            return false;
        }
        for (String tag : userTags) {
            if (allowed.contains(tag)) {
                return true;
            }
        }
        return false;
    }

    private static boolean memberMatches(MemberRule rule, AudienceUser user) {
        if (rule == null || rule.userId() == null) {
            return false;
        }
        if (rule.seeSelf() && user.userId() != null && Objects.equals(user.userId(), rule.userId())) {
            return true;
        }
        if (rule.seeDirect() && user.parentUserId() != null && Objects.equals(user.parentUserId(), rule.userId())) {
            return true;
        }
        return rule.seeTeam() && CollUtil.isNotEmpty(user.ancestorUserIds())
                && user.ancestorUserIds().contains(rule.userId());
    }

    private static void collectRoleCodes(String roleCodesJson, Set<String> tags) {
        if (StrUtil.isBlank(roleCodesJson) || tags == null) {
            return;
        }
        try {
            if (!JSONUtil.isTypeJSONArray(roleCodesJson)) {
                return;
            }
            JSONArray arr = JSONUtil.parseArray(roleCodesJson);
            for (Object item : arr) {
                if (item instanceof CharSequence) {
                    String code = String.valueOf(item).trim();
                    if (StrUtil.isNotBlank(code)) {
                        tags.add(code);
                    }
                    continue;
                }
                JSONObject obj = JSONUtil.parseObj(item);
                String code = StrUtil.blankToDefault(obj.getStr("code"), obj.getStr("value"));
                if (StrUtil.isNotBlank(code)) {
                    tags.add(code.trim());
                }
            }
        } catch (Exception ignored) {
            // ignore malformed json
        }
    }
}
