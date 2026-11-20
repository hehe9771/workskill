/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.enums;

import lombok.Getter;

/**
 * 余额流水场景
 */
@Getter
public enum MemberBalanceSceneEnum {

    ADJUST("ADJUST", "管理员调整"),
    RECHARGE("RECHARGE", "用户充值"),
    CONSUME("CONSUME", "商城下单"),
    REFUND("REFUND", "订单退款"),
    WITHDRAW("WITHDRAW", "余额提现"),
    WITHDRAW_REJECT("WITHDRAW_REJECT", "提现解冻"),
    /** 打款成功只减冻结。可用余额在申请时已扣，这条金额为 0，只用来挡住重复确认，明细不展示。 */
    WITHDRAW_CONFIRM("WITHDRAW_CONFIRM", "提现确认划走"),
    REWARD("REWARD", "活动奖励"),
    GIFTCARD("GIFTCARD", "礼品卡领取"),
    TRANSFER_OUT("TRANSFER_OUT", "余额转出"),
    TRANSFER_IN("TRANSFER_IN", "余额转入"),
    REFUND_FUND_CONVERT("REFUND_FUND_CONVERT", "退款金转入"),
    COMMISSION_CONVERT("COMMISSION_CONVERT", "佣金转入"),
    /** 支付拉起后的冻结。进行中要出现在余额明细；拉起失败会作废这条，不再展示。 */
    ORDER_HOLD("ORDER_HOLD", "组合支付冻结"),
    /** 旧的解冻流水。新的失败路径改作废冻结记录，这条仍不展示。 */
    ORDER_RELEASE("ORDER_RELEASE", "组合支付解冻");

    private final String value;
    private final String label;

    MemberBalanceSceneEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }

    /** 解冻流水和金额为 0 的提现确认不出现在余额明细。冻结本身要展示。 */
    public static boolean hiddenFromClient(String scene) {
        return ORDER_RELEASE.value.equals(scene) || WITHDRAW_CONFIRM.value.equals(scene);
    }
}
