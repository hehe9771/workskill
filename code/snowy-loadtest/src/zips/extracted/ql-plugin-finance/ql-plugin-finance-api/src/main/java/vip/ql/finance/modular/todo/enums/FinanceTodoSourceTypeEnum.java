/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.enums;

import lombok.Getter;

/**
 * 财务待办来源类型
 */
@Getter
public enum FinanceTodoSourceTypeEnum {

    REVENUE_FAIL("REVENUE_FAIL", "入账失败"),
    RISK_ALERT("RISK_ALERT", "风控预警"),
    RECON_DIFF("RECON_DIFF", "对账差异"),
    CASH_PAY_FAIL("CASH_PAY_FAIL", "打款失败");

    private final String value;
    private final String label;

    FinanceTodoSourceTypeEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public static String getLabel(String value) {
        for (FinanceTodoSourceTypeEnum item : values()) {
            if (item.getValue().equals(value)) {
                return item.getLabel();
            }
        }
        return value;
    }
}
