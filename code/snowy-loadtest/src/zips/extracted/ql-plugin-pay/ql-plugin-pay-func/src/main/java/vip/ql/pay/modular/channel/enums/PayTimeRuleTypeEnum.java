/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * 支付时段规则类型枚举
 */
@Getter
public enum PayTimeRuleTypeEnum {

    /** 全天 */
    FULL_DAY(1),

    /** 指定时段 */
    SPECIFIC_TIME(2),

    /** 工作日全天 */
    WORK_DAY(3),

    /** 工作日指定时段 */
    WORK_DAY_SPECIFIC(5);

    private final Integer code;

    PayTimeRuleTypeEnum(Integer code) {
        this.code = code;
    }

    public static PayTimeRuleTypeEnum of(Integer code) {
        return Arrays.stream(values())
                .filter(item -> item.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
