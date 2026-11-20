/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.enums;

import lombok.Getter;

/**
 * 提现审核状态
 */
@Getter
public enum FinanceCashApplyStatusEnum {

    PENDING("PENDING", "待审核"),
    APPROVED("APPROVED", "已通过"),
    REJECTED("REJECTED", "已拒绝"),
    CANCELED("CANCELED", "已取消");

    private final String value;
    private final String label;

    FinanceCashApplyStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
