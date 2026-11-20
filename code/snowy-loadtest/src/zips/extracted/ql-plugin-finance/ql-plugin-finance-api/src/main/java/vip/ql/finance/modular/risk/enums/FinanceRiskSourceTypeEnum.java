/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.enums;

import lombok.Getter;

/**
 * 风控来源类型
 */
@Getter
public enum FinanceRiskSourceTypeEnum {

    WITHDRAW("WITHDRAW", "提现"),
    TRANSFER("TRANSFER", "转账"),
    REVENUE("REVENUE", "入账");

    private final String value;
    private final String label;

    FinanceRiskSourceTypeEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
