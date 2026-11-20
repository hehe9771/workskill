/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.degrade;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserActionRatePolicyTest {

    private static final long T0 = 1_700_000_000_000L;

    private final QlDegradeProperties properties = new QlDegradeProperties();

    @Test
    void signInRejectsIpSwitchInsideThirtySecondsAndHoldsForNinety() {
        UserActionRateState state = new UserActionRateState();
        assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", T0));
        assertEquals(UserActionRatePolicy.LATER_MESSAGE,
                hit(state, UserActionRatePolicy.Kind.SIGN_IN, "2.2.2.2", T0 + 29_000));
        assertEquals(UserActionRatePolicy.LATER_MESSAGE,
                hit(state, UserActionRatePolicy.Kind.SIGN_IN, "2.2.2.2", T0 + 30_000));
        assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "2.2.2.2", T0 + 29_000 + 90_000));
    }

    @Test
    void signInAllowsIpSwitchAfterThirtySeconds() {
        UserActionRateState state = new UserActionRateState();
        assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", T0));
        assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "2.2.2.2", T0 + 30_000));
    }

    @Test
    void signInLocksAfterTenConsecutiveHotSecondsOnTheSameIp() {
        UserActionRateState state = new UserActionRateState();
        for (int sec = 0; sec < 10; sec++) {
            long base = T0 + sec * 1000L;
            assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", base));
            String secondHit = hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", base + 10);
            if (sec < 9) {
                assertNull(secondHit, "second " + sec);
            } else {
                assertEquals(UserActionRatePolicy.LATER_MESSAGE, secondHit);
            }
        }
        assertEquals(UserActionRatePolicy.LATER_MESSAGE,
                hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", T0 + 9_000 + 1_000));
    }

    @Test
    void signInQuietSecondBreaksTheHotStreak() {
        UserActionRateState state = new UserActionRateState();
        for (int sec = 0; sec < 9; sec++) {
            long base = T0 + sec * 1000L;
            assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", base));
            assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", base + 10));
        }
        assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", T0 + 9_000));
        assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", T0 + 10_000));
        assertNull(hit(state, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", T0 + 10_010));
    }

    @Test
    void withdrawLocksSecondSubmitInsideTenSecondsOnAnyIp() {
        UserActionRateState sameIp = new UserActionRateState();
        assertNull(hit(sameIp, UserActionRatePolicy.Kind.WITHDRAW, "1.1.1.1", T0));
        assertEquals(UserActionRatePolicy.BUSY_MESSAGE,
                hit(sameIp, UserActionRatePolicy.Kind.WITHDRAW, "1.1.1.1", T0 + 50));
        assertEquals(UserActionRatePolicy.BUSY_MESSAGE,
                hit(sameIp, UserActionRatePolicy.Kind.WITHDRAW, "8.8.8.8", T0 + 1_000));

        UserActionRateState otherIp = new UserActionRateState();
        assertNull(hit(otherIp, UserActionRatePolicy.Kind.WITHDRAW, "1.1.1.1", T0));
        assertEquals(UserActionRatePolicy.BUSY_MESSAGE,
                hit(otherIp, UserActionRatePolicy.Kind.WITHDRAW, "2.2.2.2", T0 + 9_000));

        UserActionRateState later = new UserActionRateState();
        assertNull(hit(later, UserActionRatePolicy.Kind.WITHDRAW, "1.1.1.1", T0));
        assertNull(hit(later, UserActionRatePolicy.Kind.WITHDRAW, "2.2.2.2", T0 + 10_000));
    }

    @Test
    void loginUsesIpSwitchAndRepeatWindow() {
        UserActionRateState switched = new UserActionRateState();
        assertNull(hit(switched, UserActionRatePolicy.Kind.LOGIN, "1.1.1.1", T0));
        assertEquals(UserActionRatePolicy.LATER_MESSAGE,
                hit(switched, UserActionRatePolicy.Kind.LOGIN, "2.2.2.2", T0 + 1_000));

        UserActionRateState repeated = new UserActionRateState();
        assertNull(hit(repeated, UserActionRatePolicy.Kind.LOGIN, "1.1.1.1", T0));
        assertEquals(UserActionRatePolicy.BUSY_MESSAGE,
                hit(repeated, UserActionRatePolicy.Kind.LOGIN, "1.1.1.1", T0 + 1_000));
        assertEquals(UserActionRatePolicy.BUSY_MESSAGE,
                hit(repeated, UserActionRatePolicy.Kind.LOGIN, "1.1.1.1", T0 + 2_000));
    }

    @Test
    void stateRoundTripsThroughRedisText() {
        UserActionRateState state = new UserActionRateState();
        hit(state, UserActionRatePolicy.Kind.SIGN_IN, "2001:db8::1", T0);
        UserActionRateState restored = UserActionRateState.decode(state.encode());
        assertEquals("2001:db8::1", restored.getLastIp());
        assertEquals(T0, restored.getLastSeenMillis());
        assertNull(hit(restored, UserActionRatePolicy.Kind.SIGN_IN, "2001:db8::1", T0 + 1_000));
        assertEquals(UserActionRatePolicy.LATER_MESSAGE,
                hit(restored, UserActionRatePolicy.Kind.SIGN_IN, "1.1.1.1", T0 + 2_000));
    }

    private String hit(UserActionRateState state, UserActionRatePolicy.Kind kind, String ip, long now) {
        return UserActionRatePolicy.inspect(state, kind, ip, now, properties);
    }
}
