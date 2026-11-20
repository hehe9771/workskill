/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * 支付路由策略枚举
 */
@Getter
public enum PayRouteStrategyEnum {

    /** 轮询 */
    ROUND_ROBIN(1),

    /** 权重 */
    WEIGHT(2),

    /** 随机 */
    RANDOM(3);

    private final Integer code;

    PayRouteStrategyEnum(Integer code) {
        this.code = code;
    }

    public static PayRouteStrategyEnum of(Integer code) {
        if (code == null || code == 0) {
            return ROUND_ROBIN;
        }
        return Arrays.stream(values())
                .filter(item -> item.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
