package vip.ql.shop.modular.meeting;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MeetingSignupStateRulesTest {

    @Test
    void confirmOnlyFromPending() {
        assertEquals("CONFIRMED", MeetingSignupStateRules.confirm("PENDING_PAY"));
        assertEquals("CONFIRMED", MeetingSignupStateRules.confirm("CONFIRMED"));
        assertThrows(CommonException.class, () -> MeetingSignupStateRules.confirm("CLOSED"));
    }

    @Test
    void releaseIsIdempotent() {
        assertEquals(0, MeetingSignupStateRules.releaseCount("CLOSED", 3));
        assertEquals(3, MeetingSignupStateRules.releaseCount("PENDING_PAY", 3));
    }
}
