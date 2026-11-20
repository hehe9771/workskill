/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.enums;

import lombok.Getter;

/**
 * 佣金补扣方向
 */
@Getter
public enum FinanceCommissionAdjustDirectionEnum {

    ADD("ADD", "补佣金"),
    DEDUCT("DEDUCT", "扣佣金");

    private final String value;
    private final String label;

    FinanceCommissionAdjustDirectionEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
