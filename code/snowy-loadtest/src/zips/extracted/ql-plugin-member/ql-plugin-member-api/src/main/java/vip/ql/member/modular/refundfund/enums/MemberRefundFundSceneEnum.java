/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.enums;

import lombok.Getter;

/**
 * 退款金流水场景
 */
@Getter
public enum MemberRefundFundSceneEnum {

    AFTER_SALE("AFTER_SALE", "售后退款"),
    DEPOSIT_REFUND("DEPOSIT_REFUND", "订金退款"),
    CONVERT_OUT("CONVERT_OUT", "转余额"),
    CONVERT_RECHARGE("CONVERT_RECHARGE", "转充值金"),
    WITHDRAW("WITHDRAW", "提现"),
    WITHDRAW_REJECT("WITHDRAW_REJECT", "提现退回"),
    /** 打款成功只减冻结。退款金在申请时已扣，这条金额为 0，只用来挡住重复确认，明细不展示。 */
    WITHDRAW_CONFIRM("WITHDRAW_CONFIRM", "提现确认划走"),
    ADJUST("ADJUST", "管理员调整");

    private final String value;
    private final String label;

    MemberRefundFundSceneEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
