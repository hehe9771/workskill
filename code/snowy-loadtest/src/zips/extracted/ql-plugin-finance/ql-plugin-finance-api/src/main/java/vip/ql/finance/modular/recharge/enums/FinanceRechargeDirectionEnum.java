/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.enums;

import lombok.Getter;

/**
 * 后台充值增减方向
 */
@Getter
public enum FinanceRechargeDirectionEnum {

    INCREASE("INCREASE", "增加"),
    DECREASE("DECREASE", "减少");

    private final String value;
    private final String label;

    FinanceRechargeDirectionEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
