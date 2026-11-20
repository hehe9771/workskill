/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.enums;

import lombok.Getter;

/**
 * 会员网体闭包状态
 */
@Getter
public enum MemberClosureStatusEnum {

    READY("READY", "就绪"),
    REBUILDING("REBUILDING", "重建中");

    private final String value;
    private final String label;

    MemberClosureStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
