/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.enums;

import lombok.Getter;

/**
 * 充值支付状态
 */
@Getter
public enum FinancePayStatusEnum {

    UNPAID("10", "未支付"),
    PAID("20", "已支付");

    private final String value;
    private final String label;

    FinancePayStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
