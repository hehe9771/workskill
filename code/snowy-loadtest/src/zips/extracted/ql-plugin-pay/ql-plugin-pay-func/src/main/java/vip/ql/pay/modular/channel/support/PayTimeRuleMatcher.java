/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.support;

import vip.ql.pay.modular.channel.enums.PayTimeRuleTypeEnum;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 支付路由开放时段匹配器
 */
public final class PayTimeRuleMatcher {

    private PayTimeRuleMatcher() {
    }

    public static boolean matches(Integer timeRuleType, LocalTime start, LocalTime end, String weekdays, LocalDateTime now) {
        if (now == null) {
            return false;
        }
        PayTimeRuleTypeEnum type = PayTimeRuleTypeEnum.of(timeRuleType);
        if (type == null) {
            return false;
        }
        return switch (type) {
            case FULL_DAY -> true;
            case SPECIFIC_TIME -> matchesSpecificTime(start, end, now.toLocalTime());
            case WORK_DAY -> matchesWeekday(weekdays, now);
            case WORK_DAY_SPECIFIC -> matchesWeekday(weekdays, now) && matchesSpecificTime(start, end, now.toLocalTime());
        };
    }

    private static boolean matchesSpecificTime(LocalTime start, LocalTime end, LocalTime time) {
        if (start == null || end == null) {
            return false;
        }
        return !time.isBefore(start) && !time.isAfter(end);
    }

    private static boolean matchesWeekday(String weekdays, LocalDateTime now) {
        if (weekdays == null || weekdays.isBlank()) {
            return false;
        }
        Set<String> daySet = Arrays.stream(weekdays.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        return daySet.contains(String.valueOf(now.getDayOfWeek().getValue()));
    }
}
