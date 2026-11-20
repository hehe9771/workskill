/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.enums;

import lombok.Getter;

/**
 * 风控预警状态
 */
@Getter
public enum FinanceRiskAlertStatusEnum {

    PENDING("PENDING", "待处理"),
    HANDLED("HANDLED", "已处理"),
    IGNORED("IGNORED", "已忽略");

    private final String value;
    private final String label;

    FinanceRiskAlertStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
