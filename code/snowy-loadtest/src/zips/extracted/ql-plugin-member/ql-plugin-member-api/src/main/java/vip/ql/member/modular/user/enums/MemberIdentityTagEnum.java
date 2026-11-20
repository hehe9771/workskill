/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.enums;

import lombok.Getter;

/**
 * 会员身份标签
 */
@Getter
public enum MemberIdentityTagEnum {

    ALLIANCE_LEADER("ALLIANCE_LEADER", "盟主"),
    /** 与盟主同属推广身份；历史码 PROMOTER，展示统一为「盟主」 */
    PROMOTER("PROMOTER", "盟主"),
    MEMBER("MEMBER", "普通用户"),
    SERVICE_PROVIDER("SERVICE_PROVIDER", "服务商"),
    WAREHOUSE_CENTER("WAREHOUSE_CENTER", "仓储中心"),
    DELIVERY_STATION("DELIVERY_STATION", "配送站"),
    INVESTMENT_CENTER("INVESTMENT_CENTER", "招商中心"),
    DISTRICT_AGENT("DISTRICT_AGENT", "区县代"),
    CITY_AGENT("CITY_AGENT", "市代/市分公司"),
    PROVINCE_AGENT("PROVINCE_AGENT", "省代/省分公司"),
    CO_FOUNDER("CO_FOUNDER", "联创"),
    SHAREHOLDER("SHAREHOLDER", "股东");

    private final String value;
    private final String label;

    MemberIdentityTagEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public static String getLabel(String value) {
        if (value == null) {
            return null;
        }
        for (MemberIdentityTagEnum item : values()) {
            if (item.value.equals(value)) {
                return item.label;
            }
        }
        return value;
    }
}
