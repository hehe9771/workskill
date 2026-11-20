/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.enums;

import lombok.Getter;

/**
 * 提现打款状态
 */
@Getter
public enum FinanceCashPayStatusEnum {

    WAIT("WAIT", "待打款"),
    PROCESSING("PROCESSING", "打款中"),
    COMPLETED("COMPLETED", "已完成"),
    FAILED("FAILED", "打款失败");

    private final String value;
    private final String label;

    FinanceCashPayStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
