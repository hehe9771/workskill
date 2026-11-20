/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.param.GrantSignPackageParam;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignInPackageDailyLimitTest {

    private SignInPackageServiceImpl service;
    private MemberFirstOrderSignService firstOrderSignService;
    private SignInSupport signInSupport;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberFirstOrderSign.class);
        service = new SignInPackageServiceImpl();
        firstOrderSignService = mock(MemberFirstOrderSignService.class);
        signInSupport = mock(SignInSupport.class);
        ReflectionTestUtils.setField(service, "firstOrderSignService", firstOrderSignService);
        ReflectionTestUtils.setField(service, "signInSupport", signInSupport);
        SignInRules rules = new SignInRules();
        rules.setDefaultBalanceRatio(93);
        rules.setDefaultSignTimes(24);
        rules.setDailySignLimit(1);
        when(signInSupport.getRules()).thenReturn(rules);
        when(firstOrderSignService.count(any())).thenReturn(0L);
        when(firstOrderSignService.save(any(MemberFirstOrderSign.class))).thenReturn(true);
    }

    @Test
    void grantPackage_copiesDailySignTimesToSnapshot() {
        GrantSignPackageParam param = grantParam();
        param.setDailySignTimes(2);
        service.grantPackage(param);
        assertEquals(Integer.valueOf(2), captureSaved().getDailySignTimesSnapshot());
    }

    @Test
    void grantPackage_nullDailySignTimes_snapshotsOne() {
        service.grantPackage(grantParam());
        assertEquals(Integer.valueOf(1), captureSaved().getDailySignTimesSnapshot());
    }

    @Test
    void grantPackage_zeroDailySignTimes_snapshotsOne() {
        GrantSignPackageParam param = grantParam();
        param.setDailySignTimes(0);
        service.grantPackage(param);
        assertEquals(Integer.valueOf(1), captureSaved().getDailySignTimesSnapshot());
    }

    @Test
    void grantPackage_poolBelowCentPerDraw_topsUpToOneCentEach() {
        GrantSignPackageParam param = grantParam();
        param.setPayAmount(new BigDecimal("39.80"));
        param.setBalanceRatio(3);
        param.setSignTimes(240);
        service.grantPackage(param);
        assertEquals(0, captureSaved().getTotalBalanceAmount().compareTo(new BigDecimal("2.40")));
        assertEquals(Integer.valueOf(240), captureSaved().getTotalSignTimes());
    }

    @Test
    void grantPackage_poolEqualToCentPerDraw_saves() {
        GrantSignPackageParam param = grantParam();
        param.setPayAmount(new BigDecimal("2.00"));
        param.setBalanceRatio(1);
        param.setSignTimes(2);
        service.grantPackage(param);
        assertEquals(0, captureSaved().getTotalBalanceAmount().compareTo(new BigDecimal("0.02")));
    }

    private MemberFirstOrderSign captureSaved() {
        ArgumentCaptor<MemberFirstOrderSign> captor = ArgumentCaptor.forClass(MemberFirstOrderSign.class);
        verify(firstOrderSignService).save(captor.capture());
        return captor.getValue();
    }

    private static GrantSignPackageParam grantParam() {
        GrantSignPackageParam p = new GrantSignPackageParam();
        p.setTenantId("-1");
        p.setBuyerUserId(245524119L);
        p.setOrderId(1207111310L);
        p.setProductId(1051831597L);
        p.setPayAmount(new BigDecimal("100.00"));
        p.setBalanceRatio(93);
        p.setSignTimes(24);
        return p;
    }

    @Test
    void resolveDailyChance_usesSnapshotInsteadOfGlobal() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setDailySignTimesSnapshot(2);
        sign.setCreateTime(new java.util.Date());
        assertEquals(2, service.resolveDailyChance(rules, 4547896799571L, sign));
    }

    @Test
    void resolveDailyChance_nullSnapshotFallsBackToGlobal() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setCreateTime(new java.util.Date());
        assertEquals(1, service.resolveDailyChance(rules, 4547896799571L, sign));
    }

    @Test
    void resolveDailyChance_snapshotIgnoresMissBonus() {
        when(signInSupport.countRewardLogs(eq(4547896799571L), eq(1207111310L), any(), any())).thenReturn(0L);
        SignInRules rules = missBonusRules();
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setUserId(836031825L);
        sign.setOrderId(1207111310L);
        sign.setDailySignTimesSnapshot(2);
        sign.setCreateTime(cn.hutool.core.date.DateUtil.offsetDay(new java.util.Date(), -10));
        assertEquals(2, service.resolveDailyChance(rules, 4547896799571L, sign));
    }

    @Test
    void resolveDailyChance_nullSnapshotStillAddsMissBonus() {
        when(signInSupport.countRewardLogs(eq(4547896799571L), eq(1207111310L), any(), any())).thenReturn(0L);
        SignInRules rules = missBonusRules();
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setUserId(836031825L);
        sign.setOrderId(1207111310L);
        sign.setDailySignTimesSnapshot(null);
        sign.setCreateTime(cn.hutool.core.date.DateUtil.offsetDay(new java.util.Date(), -10));
        assertEquals(2, service.resolveDailyChance(rules, 4547896799571L, sign));
    }

    @Test
    void signIn_snapshotTwo_allowsSecondDrawSameDay() {
        SignInRules rules = payoutRules();
        when(signInSupport.getRules()).thenReturn(rules);
        when(signInSupport.findOrderNo(1207111310L)).thenReturn("NO1");
        when(firstOrderSignService.updateById(any())).thenReturn(true);
        MemberFirstOrderSign sign = activeBalancePkg();
        sign.setDailySignTimesSnapshot(2);
        sign.setTotalSignTimes(24);
        sign.setSignedTimes(0);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(106722416L), any(), any()))
                .thenReturn(0L, 1L);

        assertEquals(1, service.signIn(4547896799571L).getSignedTimes());
        assertEquals(2, service.signIn(4547896799571L).getSignedTimes());
    }

    @Test
    void signIn_snapshotTwoAlreadyUsedTwice_throwsTodayExhausted() {
        SignInRules rules = payoutRules();
        when(signInSupport.getRules()).thenReturn(rules);
        MemberFirstOrderSign sign = activeBalancePkg();
        sign.setDailySignTimesSnapshot(2);
        sign.setSignedTimes(2);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(106722416L), any(), any()))
                .thenReturn(2L);

        CommonException ex = assertThrows(CommonException.class, () -> service.signIn(4547896799571L));
        assertEquals("今日签到次数已用完，请明天再来", ex.getMessage());
    }

    @Test
    void signIn_nullSnapshotGlobalOneAlreadyUsed_throwsTodayExhausted() {
        SignInRules rules = payoutRules();
        rules.setDailySignLimit(1);
        when(signInSupport.getRules()).thenReturn(rules);
        MemberFirstOrderSign sign = activeBalancePkg();
        sign.setDailySignTimesSnapshot(null);
        sign.setSignedTimes(1);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(106722416L), any(), any()))
                .thenReturn(1L);

        CommonException ex = assertThrows(CommonException.class, () -> service.signIn(4547896799571L));
        assertEquals("今日签到次数已用完，请明天再来", ex.getMessage());
    }

    @Test
    void signIn_remainingOneDailyTwo_secondDrawFails() {
        SignInRules rules = payoutRules();
        when(signInSupport.getRules()).thenReturn(rules);
        when(signInSupport.findOrderNo(1207111310L)).thenReturn("NO1");
        when(firstOrderSignService.updateById(any())).thenReturn(true);
        MemberFirstOrderSign sign = activeBalancePkg();
        sign.setDailySignTimesSnapshot(2);
        sign.setTotalSignTimes(1);
        sign.setSignedTimes(0);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(106722416L), any(), any()))
                .thenReturn(0L);

        assertEquals(1, service.signIn(4547896799571L).getSignedTimes());
        assertThrows(CommonException.class, () -> service.signIn(4547896799571L));
    }

    private static SignInRules payoutRules() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        rules.setLastDayPayoutRemain(false);
        SignInRules.LotteryTier tier = new SignInRules.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(100);
        rules.setLotteryTiers(List.of(tier));
        return rules;
    }

    private static SignInRules missBonusRules() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        SignInRules.DynamicRule rule = new SignInRules.DynamicRule();
        rule.setType("MISS_CONSECUTIVE_DAYS");
        rule.setDays(3);
        rule.setExtraSignTimes(1);
        rule.setEnabled(true);
        rules.setDynamicRules(List.of(rule));
        return rules;
    }

    private static MemberFirstOrderSign activeBalancePkg() {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(106722416L);
        sign.setUserId(836031825L);
        sign.setOrderId(1207111310L);
        sign.setStatus("ACTIVE");
        sign.setTotalSignTimes(24);
        sign.setTotalBalanceAmount(new BigDecimal("93.00"));
        sign.setGrantedBalance(BigDecimal.ZERO);
        sign.setTotalVoucherAmount(BigDecimal.ZERO);
        sign.setGrantedVoucher(BigDecimal.ZERO);
        sign.setActualAccount("BALANCE");
        sign.setCreateTime(new java.util.Date());
        return sign;
    }
}
