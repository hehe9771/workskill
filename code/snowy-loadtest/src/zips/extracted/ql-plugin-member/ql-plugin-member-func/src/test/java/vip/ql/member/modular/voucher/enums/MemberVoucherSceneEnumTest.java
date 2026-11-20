package vip.ql.member.modular.voucher.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MemberVoucherSceneEnumTest {
    @Test
    void valuesMatchSpec() {
        assertEquals("ORDER_GRANT", MemberVoucherSceneEnum.ORDER_GRANT.getValue());
        assertEquals("ORDER_PAY", MemberVoucherSceneEnum.ORDER_PAY.getValue());
        assertEquals("ORDER_REFUND", MemberVoucherSceneEnum.ORDER_REFUND.getValue());
        assertEquals("REFUND_CLAWBACK", MemberVoucherSceneEnum.REFUND_CLAWBACK.getValue());
    }
}
