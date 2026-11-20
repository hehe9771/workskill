/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.enums;

import lombok.Getter;

/**
 * 财务待办状态
 */
@Getter
public enum FinanceTodoStatusEnum {

    PENDING("PENDING", "待处理"),
    DONE("DONE", "已完成");

    private final String value;
    private final String label;

    FinanceTodoStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
