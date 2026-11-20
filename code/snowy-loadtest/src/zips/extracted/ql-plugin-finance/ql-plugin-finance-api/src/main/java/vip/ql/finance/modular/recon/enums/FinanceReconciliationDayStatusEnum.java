/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.enums;

import lombok.Getter;

/**
 * 日对账状态
 */
@Getter
public enum FinanceReconciliationDayStatusEnum {

    PENDING("PENDING", "待对账"),
    BALANCED("BALANCED", "已平账"),
    DIFF("DIFF", "有差异");

    private final String value;
    private final String label;

    FinanceReconciliationDayStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
