/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.enums;

import lombok.Getter;

/**
 * 结算状态
 */
@Getter
public enum FinanceSettleStatusEnum {

    PENDING("PENDING", "待结算"),
    SETTLED("SETTLED", "已结算"),
    REFUNDED("REFUNDED", "已冲销");

    private final String value;
    private final String label;

    FinanceSettleStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
