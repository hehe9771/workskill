/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.enums;

import lombok.Getter;

/**
 * 欠款状态
 */
@Getter
public enum FinanceDebtStatusEnum {

    UNPAID("UNPAID", "未还清"),
    PAID("PAID", "已还清");

    private final String value;
    private final String label;

    FinanceDebtStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
