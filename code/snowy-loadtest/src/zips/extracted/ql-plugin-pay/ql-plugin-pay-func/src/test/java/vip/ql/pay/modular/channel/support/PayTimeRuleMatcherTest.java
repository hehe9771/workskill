package vip.ql.pay.modular.channel.support;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

class PayTimeRuleMatcherTest {
    @Test
    void fullDayAlwaysTrue() {
        assertTrue(PayTimeRuleMatcher.matches(1, null, null, null,
                LocalDateTime.of(2026, 9, 1, 3, 0)));
    }

    @Test
    void specificTimeInclusiveNoOvernight() {
        LocalTime s = LocalTime.of(9, 0, 0);
        LocalTime e = LocalTime.of(22, 0, 0);
        assertTrue(PayTimeRuleMatcher.matches(2, s, e, null, LocalDateTime.of(2026, 9, 1, 9, 0)));
        assertTrue(PayTimeRuleMatcher.matches(2, s, e, null, LocalDateTime.of(2026, 9, 1, 22, 0)));
        assertFalse(PayTimeRuleMatcher.matches(2, s, e, null, LocalDateTime.of(2026, 9, 1, 8, 59)));
    }

    @Test
    void workDayUsesWeekdaysMondayIs1() {
        LocalDateTime tue = LocalDateTime.of(2026, 9, 1, 12, 0); // 周二
        assertTrue(PayTimeRuleMatcher.matches(3, null, null, "1,2,3,4,5", tue));
        assertFalse(PayTimeRuleMatcher.matches(3, null, null, "6,7", tue));
    }

    @Test
    void workDaySpecificRequiresBoth() {
        LocalDateTime tueNight = LocalDateTime.of(2026, 9, 1, 23, 0);
        assertFalse(PayTimeRuleMatcher.matches(5, LocalTime.of(9, 0), LocalTime.of(22, 0), "1,2,3,4,5", tueNight));
    }

    @Test
    void nullTypeIsFalse() {
        assertFalse(PayTimeRuleMatcher.matches(null, null, null, null, LocalDateTime.now()));
    }
}
