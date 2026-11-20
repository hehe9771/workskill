package vip.ql.pay.modular.channel.service.impl;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteRule;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PayChannelConfigServiceImplTest {

    private final PayChannelConfigServiceImpl service = new PayChannelConfigServiceImpl();

    @Test
    void omittedStatusKeepsEnabledMerchantForQuotaValidation() {
        PayMerchant persisted = new PayMerchant();
        persisted.setId(1L);
        persisted.setStatus(1);
        persisted.setDailyQuota(new BigDecimal("50"));

        PayMerchant request = new PayMerchant();
        request.setId(1L);
        request.setDailyQuota(new BigDecimal("50"));

        PayMerchant merged = PayChannelConfigServiceImpl.mergeMerchantForQuotaValidation(persisted, request);

        assertEquals(1, merged.getStatus());
        assertEquals(new BigDecimal("50"), merged.getDailyQuota());
    }

    @Test
    void saveRouteRejectsUnknownUserCohort() {
        PayRouteRule rule = baseRouteRule();
        rule.setUserCohort("VIP");

        CommonException ex = assertThrows(CommonException.class, () -> service.saveRoute(rule));
        assertEquals("适用用户只能是新用户或老用户", ex.getMsg());
    }

    @Test
    void saveRouteRejectsUnknownOrderKind() {
        PayRouteRule rule = baseRouteRule();
        rule.setOrderKind("FIRST");

        CommonException ex = assertThrows(CommonException.class, () -> service.saveRoute(rule));
        assertEquals("适用订单只能是体验单或非体验单", ex.getMsg());
    }

    @Test
    void saveRouteRejectsSpecificTimeWithoutStartTime() {
        PayRouteRule rule = baseRouteRule();
        rule.setTimeRuleType(2);
        rule.setStartTime(null);
        rule.setEndTime(LocalTime.of(18, 0));

        CommonException ex = assertThrows(CommonException.class, () -> service.saveRoute(rule));
        assertEquals("指定时段规则需填写开始时间", ex.getMsg());
    }

    @Test
    void saveRouteRejectsSpecificTimeWithoutEndTime() {
        PayRouteRule rule = baseRouteRule();
        rule.setTimeRuleType(2);
        rule.setStartTime(LocalTime.of(9, 0));
        rule.setEndTime(null);

        CommonException ex = assertThrows(CommonException.class, () -> service.saveRoute(rule));
        assertEquals("指定时段规则需填写结束时间", ex.getMsg());
    }

    @Test
    void saveRouteRejectsWorkDayWithoutWeekdays() {
        PayRouteRule rule = baseRouteRule();
        rule.setTimeRuleType(3);
        rule.setWeekdays(null);

        CommonException ex = assertThrows(CommonException.class, () -> service.saveRoute(rule));
        assertEquals("工作日规则需至少选择一个工作日", ex.getMsg());
    }

    @Test
    void saveRouteRejectsWorkDaySpecificWithoutWeekdays() {
        PayRouteRule rule = baseRouteRule();
        rule.setTimeRuleType(5);
        rule.setStartTime(LocalTime.of(9, 0));
        rule.setEndTime(LocalTime.of(18, 0));
        rule.setWeekdays("  ");

        CommonException ex = assertThrows(CommonException.class, () -> service.saveRoute(rule));
        assertEquals("工作日规则需至少选择一个工作日", ex.getMsg());
    }

    @Test
    void saveRouteRejectsWorkDaySpecificWithoutStartTime() {
        PayRouteRule rule = baseRouteRule();
        rule.setTimeRuleType(5);
        rule.setStartTime(null);
        rule.setEndTime(LocalTime.of(18, 0));
        rule.setWeekdays("1,2,3,4,5");

        CommonException ex = assertThrows(CommonException.class, () -> service.saveRoute(rule));
        assertEquals("指定时段规则需填写开始时间", ex.getMsg());
    }

    private static PayRouteRule baseRouteRule() {
        PayRouteRule rule = new PayRouteRule();
        rule.setRuleCode("TEST");
        rule.setRuleName("测试规则");
        rule.setFeeRate(BigDecimal.ZERO);
        return rule;
    }
}
