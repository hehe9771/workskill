/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.enums;

import lombok.Getter;

/**
 * 角色资金流水场景
 */
@Getter
public enum FinanceRoleFlowSceneEnum {

    SETTLE("SETTLE", "订单入账"),
    BIZ_ALLOC("BIZ_ALLOC", "招商分配入账"),
    BIZ_PAYMENT("BIZ_PAYMENT", "招商业务收款"),
    WITHDRAW("WITHDRAW", "提现"),
    TRANSFER_OUT("TRANSFER_OUT", "转出"),
    TRANSFER_IN("TRANSFER_IN", "转入"),
    ADJUST("ADJUST", "调整");

    private final String value;
    private final String label;

    FinanceRoleFlowSceneEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
