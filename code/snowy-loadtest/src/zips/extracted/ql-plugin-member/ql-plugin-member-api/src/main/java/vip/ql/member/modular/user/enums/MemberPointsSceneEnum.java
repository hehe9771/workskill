/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.enums;

import lombok.Getter;

/**
 * 积分流水场景
 */
@Getter
public enum MemberPointsSceneEnum {

    ADJUST("ADJUST", "管理员调整"),
    ORDER_GIFT("ORDER_GIFT", "下单赠送"),
    SIGN("SIGN", "签到奖励"),
    CONSUME("CONSUME", "积分抵扣"),
    EXCHANGE("EXCHANGE", "积分兑换"),
    REFUND("REFUND", "订单退回");

    private final String value;
    private final String label;

    MemberPointsSceneEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
