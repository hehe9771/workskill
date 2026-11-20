/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.enums;

import lombok.Getter;

/**
 * 推荐人改绑重建任务状态
 */
@Getter
public enum MemberRebindTaskStatusEnum {

    PENDING("PENDING", "待处理"),
    RUNNING("RUNNING", "运行中"),
    SUCCESS("SUCCESS", "成功"),
    FAILED("FAILED", "失败"),
    CANCELLED("CANCELLED", "已取消");

    private final String value;
    private final String label;

    MemberRebindTaskStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
