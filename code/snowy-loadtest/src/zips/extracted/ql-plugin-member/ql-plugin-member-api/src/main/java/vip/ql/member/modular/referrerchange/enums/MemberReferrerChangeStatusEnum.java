/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.enums;

import lombok.Getter;

/**
 * 推荐人变更审核状态
 */
@Getter
public enum MemberReferrerChangeStatusEnum {

    PENDING("PENDING", "待审核"),
    PASS("PASS", "已通过"),
    REJECT("REJECT", "已驳回");

    private final String value;
    private final String label;

    MemberReferrerChangeStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public static String labelOf(String value) {
        for (MemberReferrerChangeStatusEnum item : values()) {
            if (item.value.equals(value)) {
                return item.label;
            }
        }
        return value;
    }
}
