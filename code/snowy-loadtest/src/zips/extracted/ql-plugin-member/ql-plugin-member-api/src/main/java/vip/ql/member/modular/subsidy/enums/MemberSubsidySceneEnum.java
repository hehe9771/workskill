/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.subsidy.enums;

import lombok.Getter;

/**
 * 补贴券流水场景
 */
@Getter
public enum MemberSubsidySceneEnum {

    LOTTERY_GRANT("LOTTERY_GRANT", "签到发放"),
    LOTTERY_CLAWBACK("LOTTERY_CLAWBACK", "抽奖追回"),
    ORDER_PAY("ORDER_PAY", "下单补贴券支付"),
    ORDER_REFUND("ORDER_REFUND", "取消退款回补"),
    COMMISSION_CONVERT("COMMISSION_CONVERT", "佣金转入"),
    ADJUST("ADJUST", "管理员调整"),
    /** 下单预处理冻结，支付成功前不出现在 C 端明细。 */
    ORDER_HOLD("ORDER_HOLD", "下单冻结"),
    /** 未支付取消解冻，不记退款。 */
    ORDER_RELEASE("ORDER_RELEASE", "下单解冻");

    private final String value;
    private final String label;

    MemberSubsidySceneEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public static boolean hiddenFromClient(String scene) {
        return ORDER_HOLD.value.equals(scene) || ORDER_RELEASE.value.equals(scene);
    }
}
