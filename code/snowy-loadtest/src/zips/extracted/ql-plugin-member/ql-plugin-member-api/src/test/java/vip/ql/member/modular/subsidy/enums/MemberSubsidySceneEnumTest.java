/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.subsidy.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MemberSubsidySceneEnumTest {

    @Test
    void sceneValuesAreLotteryGrantOrderPayOrderRefund() {
        assertEquals("LOTTERY_GRANT", MemberSubsidySceneEnum.LOTTERY_GRANT.getValue());
        assertEquals("ORDER_PAY", MemberSubsidySceneEnum.ORDER_PAY.getValue());
        assertEquals("ORDER_REFUND", MemberSubsidySceneEnum.ORDER_REFUND.getValue());
        assertEquals("ADJUST", MemberSubsidySceneEnum.ADJUST.getValue());
        assertEquals("管理员调整", MemberSubsidySceneEnum.ADJUST.getLabel());
    }
}
