/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商品购买人群：招商受益角色码 ↔ 会员身份标签
 * @author lyq
 */
public final class PurchaseEligibilityHelper {

    public static final String ALL = "ALL";
    public static final String SERVICE_ALLIANCE_ONLY = "SERVICE_ALLIANCE_ONLY";

    private static final Map<String, Set<String>> CODE_TO_TAGS = new LinkedHashMap<>();

    static {
        CODE_TO_TAGS.put("providerB", Set.of(MemberIdentityTagEnum.SERVICE_PROVIDER.getValue()));
        CODE_TO_TAGS.put("deliveryStation", Set.of(
                MemberIdentityTagEnum.DELIVERY_STATION.getValue(),
                MemberIdentityTagEnum.ALLIANCE_LEADER.getValue()));
        CODE_TO_TAGS.put("custom_delivery", Set.of(MemberIdentityTagEnum.DELIVERY_STATION.getValue()));
        CODE_TO_TAGS.put("deliveryWarehouse", Set.of(MemberIdentityTagEnum.WAREHOUSE_CENTER.getValue()));
        CODE_TO_TAGS.put("agentDistrict", Set.of(MemberIdentityTagEnum.DISTRICT_AGENT.getValue()));
        CODE_TO_TAGS.put("agentCity", Set.of(MemberIdentityTagEnum.CITY_AGENT.getValue()));
        CODE_TO_TAGS.put("agentProvince", Set.of(MemberIdentityTagEnum.PROVINCE_AGENT.getValue()));
        CODE_TO_TAGS.put("investment", Set.of(MemberIdentityTagEnum.INVESTMENT_CENTER.getValue()));
        CODE_TO_TAGS.put("shareholder", Set.of(MemberIdentityTagEnum.SHAREHOLDER.getValue()));
        CODE_TO_TAGS.put("cofounder", Set.of(MemberIdentityTagEnum.CO_FOUNDER.getValue()));
        // 盟主：现行 custom_stationmaster，历史 custom_meng / providerA。两种身份码界面都显示「盟主」
        Set<String> allianceLeaderTags = Set.of(
                MemberIdentityTagEnum.ALLIANCE_LEADER.getValue(),
                MemberIdentityTagEnum.PROMOTER.getValue());
        CODE_TO_TAGS.put("custom_stationmaster", allianceLeaderTags);
        CODE_TO_TAGS.put("custom_meng", allianceLeaderTags);
        CODE_TO_TAGS.put("providerA", allianceLeaderTags);
    }

    private static final Set<String> SERVICE_ALLIANCE_TAGS = Set.of(
            MemberIdentityTagEnum.SERVICE_PROVIDER.getValue(),
            MemberIdentityTagEnum.ALLIANCE_LEADER.getValue(),
            MemberIdentityTagEnum.PROMOTER.getValue(),
            MemberIdentityTagEnum.DELIVERY_STATION.getValue());

    private PurchaseEligibilityHelper() {
    }

    public static boolean isAll(String purchaseEligibility) {
        return StrUtil.isBlank(purchaseEligibility) || ALL.equalsIgnoreCase(purchaseEligibility.trim());
    }

    public static Set<String> resolveAllowedIdentityTags(String purchaseEligibility) {
        if (isAll(purchaseEligibility)) {
            return Collections.emptySet();
        }
        String raw = purchaseEligibility.trim();
        if (SERVICE_ALLIANCE_ONLY.equalsIgnoreCase(raw)) {
            return new LinkedHashSet<>(SERVICE_ALLIANCE_TAGS);
        }
        Set<String> tags = new LinkedHashSet<>();
        for (String code : splitCodes(raw)) {
            Set<String> mapped = CODE_TO_TAGS.get(code);
            if (mapped != null) {
                tags.addAll(mapped);
            }
        }
        return tags;
    }

    public static boolean isAllowed(String purchaseEligibility, String buyerIdentityTag) {
        if (isAll(purchaseEligibility)) {
            return true;
        }
        Set<String> allowed = resolveAllowedIdentityTags(purchaseEligibility);
        if (allowed.isEmpty()) {
            return false;
        }
        return StrUtil.isNotBlank(buyerIdentityTag) && allowed.contains(buyerIdentityTag);
    }

    public static boolean isBenefitLevelAllowed(String userBenefitLevel, String minBenefitLevel) {
        if (StrUtil.isBlank(minBenefitLevel)) {
            return true;
        }
        int requiredOrdinal = benefitLevelOrdinal(minBenefitLevel);
        return requiredOrdinal > 0 && benefitLevelOrdinal(userBenefitLevel) >= requiredOrdinal;
    }

    public static int benefitLevelOrdinal(String benefitLevel) {
        if (StrUtil.isBlank(benefitLevel)) {
            return 0;
        }
        String normalized = benefitLevel.trim().toUpperCase();
        if (!normalized.matches("V[1-9]\\d*")) {
            return 0;
        }
        try {
            return Integer.parseInt(normalized.substring(1));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static String buildCrowdLabel(String purchaseEligibility, Function<String, String> codeToName) {
        if (isAll(purchaseEligibility)) {
            return "全部";
        }
        String raw = purchaseEligibility.trim();
        if (SERVICE_ALLIANCE_ONLY.equalsIgnoreCase(raw)) {
            return "仅限：服务商、盟主";
        }
        String names = splitCodes(raw).stream()
                .map(code -> {
                    if (codeToName != null) {
                        String name = codeToName.apply(code);
                        if (StrUtil.isNotBlank(name)) {
                            return name;
                        }
                    }
                    return code;
                })
                .collect(Collectors.joining("、"));
        return StrUtil.isBlank(names) ? "仅限指定角色" : "仅限：" + names;
    }

    public static java.util.List<String> splitCodes(String purchaseEligibility) {
        if (StrUtil.isBlank(purchaseEligibility)) {
            return Collections.emptyList();
        }
        return Arrays.stream(purchaseEligibility.split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }
}
