/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.enums;

import lombok.Getter;

/**
 * 充值金流水场景
 */
@Getter
public enum MemberRechargeFundSceneEnum {

    HISTORY("HISTORY", "历史迁移"),
    RECHARGE("RECHARGE", "充值"),
    ADJUST("ADJUST", "管理员调整"),
    CONSUME("CONSUME", "下单消费"),
    CONSUME_RESTORE("CONSUME_RESTORE", "取消回补"),
    /** 支付拉起后的冻结，进行中要出现在充值金明细。拉起失败会作废，不再展示。 */
    ORDER_HOLD("ORDER_HOLD", "下单冻结"),
    /** 未支付取消解冻，不记退款。 */
    ORDER_RELEASE("ORDER_RELEASE", "下单解冻"),
    ORDER_REFUND("ORDER_REFUND", "售后退回"),
    TRANSFER_OUT("TRANSFER_OUT", "互转转出"),
    TRANSFER_IN("TRANSFER_IN", "互转转入"),
    REFUND_FUND_IN("REFUND_FUND_IN", "退款金转入"),
    WITHDRAW("WITHDRAW", "提现"),
    WITHDRAW_REJECT("WITHDRAW_REJECT", "提现退回");

    private final String value;
    private final String label;

    MemberRechargeFundSceneEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public static MemberRechargeFundSceneEnum fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (MemberRechargeFundSceneEnum item : values()) {
            if (item.value.equals(value)) {
                return item;
            }
        }
        return null;
    }

    public static boolean hiddenFromClient(String scene) {
        return ORDER_RELEASE.value.equals(scene);
    }
}
