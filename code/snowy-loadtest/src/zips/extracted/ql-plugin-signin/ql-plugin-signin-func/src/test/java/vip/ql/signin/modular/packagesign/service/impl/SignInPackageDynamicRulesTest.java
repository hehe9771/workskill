package vip.ql.signin.modular.packagesign.service.impl;

import cn.hutool.core.date.DateUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 签到动态规则 MISS_CONSECUTIVE_DAYS。
 */
class SignInPackageDynamicRulesTest {

    private SignInPackageServiceImpl service;
    private SignInSupport signInSupport;

    @BeforeEach
    void setUp() {
        service = new SignInPackageServiceImpl();
        signInSupport = mock(SignInSupport.class);
        ReflectionTestUtils.setField(service, "signInSupport", signInSupport);
    }

    @Test
    void resolveDynamicExtra_missedThreeDays_grantsExtraOne() {
        when(signInSupport.countRewardLogs(eq(4547896799571L), eq(1207111310L), any(), any())).thenReturn(0L);
        MemberFirstOrderSign sign = activeSign(DateUtil.offsetDay(new Date(), -10));
        SignInRules rules = rulesWithMiss(3, 1, true);
        int bonus = service.resolveDynamicExtraSignTimes(rules, 4547896799571L, sign);
        assertEquals(1, bonus);
    }

    @Test
    void resolveDynamicExtra_signedInWindow_noBonus() {
        when(signInSupport.countRewardLogs(eq(4547896799571L), eq(1207111310L), any(), any())).thenReturn(1L);
        MemberFirstOrderSign sign = activeSign(DateUtil.offsetDay(new Date(), -10));
        assertEquals(0, service.resolveDynamicExtraSignTimes(rulesWithMiss(3, 1, true), 4547896799571L, sign));
    }

    @Test
    void resolveDynamicExtra_packageCreatedInsideWindow_noBonus() {
        when(signInSupport.countRewardLogs(eq(4547896799571L), eq(1207111310L), any(), any())).thenReturn(0L);
        MemberFirstOrderSign sign = activeSign(DateUtil.offsetDay(new Date(), -1));
        assertEquals(0, service.resolveDynamicExtraSignTimes(rulesWithMiss(3, 1, true), 4547896799571L, sign));
        assertFalse(service.missedConsecutiveDaysWithAvailablePackage(4547896799571L, sign, 3));
    }

    @Test
    void resolveDynamicExtra_disabledRule_noBonus() {
        when(signInSupport.countRewardLogs(eq(4547896799571L), eq(1207111310L), any(), any())).thenReturn(0L);
        assertEquals(0, service.resolveDynamicExtraSignTimes(
                rulesWithMiss(3, 1, false), 4547896799571L, activeSign(DateUtil.offsetDay(new Date(), -10))));
    }

    @Test
    void missedConsecutiveDays_trueWhenNoSignAndPackageAvailable() {
        when(signInSupport.countRewardLogs(eq(4547896799571L), eq(1207111310L), any(), any())).thenReturn(0L);
        assertTrue(service.missedConsecutiveDaysWithAvailablePackage(
                4547896799571L, activeSign(DateUtil.offsetDay(new Date(), -10)), 3));
    }

    private static MemberFirstOrderSign activeSign(Date createTime) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setUserId(836031825L);
        sign.setOrderId(1207111310L);
        sign.setStatus("ACTIVE");
        sign.setSignedTimes(0);
        sign.setTotalSignTimes(24);
        sign.setCreateTime(createTime);
        return sign;
    }

    private static SignInRules rulesWithMiss(int days, int extra, boolean enabled) {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        SignInRules.DynamicRule rule = new SignInRules.DynamicRule();
        rule.setType("MISS_CONSECUTIVE_DAYS");
        rule.setDays(days);
        rule.setExtraSignTimes(extra);
        rule.setEnabled(enabled);
        rules.setDynamicRules(List.of(rule));
        return rules;
    }
}
