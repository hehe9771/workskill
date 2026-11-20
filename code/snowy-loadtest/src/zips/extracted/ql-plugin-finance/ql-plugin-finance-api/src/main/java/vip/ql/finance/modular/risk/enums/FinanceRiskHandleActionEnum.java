/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.enums;

import lombok.Getter;

/**
 * 风控处理动作
 */
@Getter
public enum FinanceRiskHandleActionEnum {

    HANDLE("HANDLE", "处理"),
    IGNORE("IGNORE", "忽略");

    private final String value;
    private final String label;

    FinanceRiskHandleActionEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
