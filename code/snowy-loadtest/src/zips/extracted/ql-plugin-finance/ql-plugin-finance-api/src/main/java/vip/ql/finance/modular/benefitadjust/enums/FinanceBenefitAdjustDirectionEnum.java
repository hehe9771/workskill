/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.benefitadjust.enums;

import lombok.Getter;

/**
 * 权益调整方向
 */
@Getter
public enum FinanceBenefitAdjustDirectionEnum {

    ADD("ADD", "增加权益"),
    DEDUCT("DEDUCT", "减少权益");

    private final String value;
    private final String label;

    FinanceBenefitAdjustDirectionEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
