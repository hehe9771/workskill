/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.enums;

import cn.hutool.core.util.StrUtil;

import java.util.Map;

/**
 * 角色编码 ↔ 会员身份标签（订单分佣引擎仍使用 identityTag）
 */
public final class BeneficiaryMemberRoleMapper {

    public enum RegionLevel {
        NONE, PROVINCE, CITY, DISTRICT
    }

    private static final Map<String, String> BENEFICIARY_TO_IDENTITY = Map.ofEntries(
            Map.entry("providerA", MemberIdentityTagEnum.PROMOTER.getValue()),
            Map.entry("providerB", MemberIdentityTagEnum.SERVICE_PROVIDER.getValue()),
            Map.entry("deliveryStation", MemberIdentityTagEnum.DELIVERY_STATION.getValue()),
            Map.entry("deliveryWarehouse", MemberIdentityTagEnum.WAREHOUSE_CENTER.getValue()),
            Map.entry("agentDistrict", MemberIdentityTagEnum.DISTRICT_AGENT.getValue()),
            Map.entry("agentCity", MemberIdentityTagEnum.CITY_AGENT.getValue()),
            Map.entry("agentProvince", MemberIdentityTagEnum.PROVINCE_AGENT.getValue()),
            Map.entry("shareholder", MemberIdentityTagEnum.SHAREHOLDER.getValue()),
            Map.entry("cofounder", MemberIdentityTagEnum.CO_FOUNDER.getValue()),
            Map.entry("branch", MemberIdentityTagEnum.PROVINCE_AGENT.getValue()),
            Map.entry("citycompany", MemberIdentityTagEnum.CITY_AGENT.getValue()),
            Map.entry("investment", MemberIdentityTagEnum.INVESTMENT_CENTER.getValue()),
            Map.entry("custom_stationmaster", MemberIdentityTagEnum.ALLIANCE_LEADER.getValue()),
            Map.entry("custom_meng", MemberIdentityTagEnum.ALLIANCE_LEADER.getValue()),
            Map.entry("custom_waterfactory", MemberIdentityTagEnum.WAREHOUSE_CENTER.getValue()),
            Map.entry("curstom_waterfactory", MemberIdentityTagEnum.WAREHOUSE_CENTER.getValue()),
            Map.entry("curtom_carrier", MemberIdentityTagEnum.DELIVERY_STATION.getValue()),
            Map.entry("custom_car", MemberIdentityTagEnum.DELIVERY_STATION.getValue())
    );

    /** identityTag → 默认主角色（一对多时取标准角色；盟主统一走 custom_stationmaster） */
    private static final Map<String, String> IDENTITY_TO_PRIMARY_BENEFICIARY = Map.ofEntries(
            Map.entry(MemberIdentityTagEnum.PROMOTER.getValue(), "custom_stationmaster"),
            Map.entry(MemberIdentityTagEnum.ALLIANCE_LEADER.getValue(), "custom_stationmaster"),
            Map.entry(MemberIdentityTagEnum.SERVICE_PROVIDER.getValue(), "providerB"),
            Map.entry(MemberIdentityTagEnum.WAREHOUSE_CENTER.getValue(), "deliveryWarehouse"),
            Map.entry(MemberIdentityTagEnum.DELIVERY_STATION.getValue(), "deliveryStation"),
            Map.entry(MemberIdentityTagEnum.DISTRICT_AGENT.getValue(), "agentDistrict"),
            Map.entry(MemberIdentityTagEnum.CITY_AGENT.getValue(), "agentCity"),
            Map.entry(MemberIdentityTagEnum.PROVINCE_AGENT.getValue(), "agentProvince"),
            Map.entry(MemberIdentityTagEnum.SHAREHOLDER.getValue(), "shareholder"),
            Map.entry(MemberIdentityTagEnum.CO_FOUNDER.getValue(), "cofounder"),
            Map.entry(MemberIdentityTagEnum.INVESTMENT_CENTER.getValue(), "investment")
    );

    private BeneficiaryMemberRoleMapper() {
    }

    public static String toIdentityTag(String beneficiaryCode) {
        if (StrUtil.isBlank(beneficiaryCode)) {
            return null;
        }
        return BENEFICIARY_TO_IDENTITY.get(beneficiaryCode);
    }

    public static String inferBeneficiaryFromIdentity(String identityTag) {
        if (StrUtil.isBlank(identityTag)) {
            return null;
        }
        return IDENTITY_TO_PRIMARY_BENEFICIARY.get(identityTag);
    }

    /**
     * 会员列表按角色 Tab 筛选时的编码别名展开。
     * 历史错拼/旧编码与现行编码并存，统计与筛选需双向命中：
     * - 盟主：历史 providerA、custom_meng ↔ 现行 custom_stationmaster
     * - 水厂：历史 curstom_waterfactory（配置表错拼）↔ 现行 custom_waterfactory
     * - 承运商：历史 curtom_carrier ↔ 现行 custom_car
     */
    public static java.util.Set<String> expandFilterCodes(String beneficiaryCode) {
        if (StrUtil.isBlank(beneficiaryCode)) {
            return java.util.Set.of();
        }
        if ("providerA".equals(beneficiaryCode)
                || "custom_stationmaster".equals(beneficiaryCode)
                || "custom_meng".equals(beneficiaryCode)) {
            return java.util.Set.of("providerA", "custom_stationmaster", "custom_meng");
        }
        if ("custom_waterfactory".equals(beneficiaryCode)
                || "curstom_waterfactory".equals(beneficiaryCode)) {
            return java.util.Set.of("custom_waterfactory", "curstom_waterfactory");
        }
        if ("custom_car".equals(beneficiaryCode)
                || "curtom_carrier".equals(beneficiaryCode)) {
            return java.util.Set.of("custom_car", "curtom_carrier");
        }
        return java.util.Set.of(beneficiaryCode);
    }

    /** 写入会员扩展时统一角色编码（盟主统一 custom_stationmaster；水厂统一正确拼写 custom_waterfactory） */
    public static String canonicalizeBeneficiaryCode(String beneficiaryCode) {
        if ("providerA".equals(beneficiaryCode) || "custom_meng".equals(beneficiaryCode)) {
            return "custom_stationmaster";
        }
        if ("curstom_waterfactory".equals(beneficiaryCode)) {
            return "custom_waterfactory";
        }
        return beneficiaryCode;
    }

    public static RegionLevel regionLevel(String beneficiaryCode) {
        if (StrUtil.isBlank(beneficiaryCode)) {
            return RegionLevel.NONE;
        }
        return switch (beneficiaryCode) {
            case "agentProvince", "branch" -> RegionLevel.PROVINCE;
            case "agentCity", "citycompany" -> RegionLevel.CITY;
            case "agentDistrict", "investment", "deliveryStation", "deliveryWarehouse",
                 "custom_stationmaster", "custom_meng",
                 "custom_waterfactory", "curstom_waterfactory",
                 "curtom_carrier", "custom_car" -> RegionLevel.DISTRICT;
            default -> RegionLevel.NONE;
        };
    }

    public static void validateRegion(String beneficiaryCode, String province, String city, String district) {
        RegionLevel level = regionLevel(beneficiaryCode);
        if (level == RegionLevel.NONE) {
            return;
        }
        if (StrUtil.isBlank(province)) {
            throw new vip.ql.common.exception.CommonException("请填写管辖省");
        }
        if (level == RegionLevel.PROVINCE) {
            return;
        }
        if (StrUtil.isBlank(city)) {
            throw new vip.ql.common.exception.CommonException("请填写管辖市");
        }
        if (level == RegionLevel.CITY) {
            return;
        }
        if (StrUtil.isBlank(district)) {
            throw new vip.ql.common.exception.CommonException("请填写管辖区县");
        }
    }
}
