/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.enums;

import lombok.Getter;

/**
 * 对账差异状态
 */
@Getter
public enum FinanceReconciliationDiffStatusEnum {

    PENDING("PENDING", "待处理"),
    HANDLED("HANDLED", "已处理");

    private final String value;
    private final String label;

    FinanceReconciliationDiffStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
