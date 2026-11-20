/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.result.SignInChanceSummaryResult;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.api.result.SignInZoneChanceResult;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SignInPackageAccountDrawTest {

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
        when(signInSupport.getRules()).thenReturn(payoutRules());
    }

    @Test
    void signIn_accountFiltersOtherZone() {
        MemberFirstOrderSign sign = activePackage(106722416L, "COMMISSION");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(106722416L), any(), any()))
                .thenReturn(0L);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.signIn(4547896799571L, "BALANCE"));
        assertEquals("暂无可用签到机会", ex.getMessage());
    }

    @Test
    void signIn_nullActualAccountCountsAsBalance() {
        MemberFirstOrderSign sign = activePackage(106722416L, null);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        when(signInSupport.findOrderNo(1207111310L)).thenReturn("NO1");
        when(firstOrderSignService.updateById(any())).thenReturn(true);
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(106722416L), any(), any()))
                .thenReturn(0L);

        assertEquals(1, service.signIn(4547896799571L, "BALANCE").getSignedTimes());
    }

    @Test
    void summaryChance_splitsZones() {
        MemberFirstOrderSign balance = summaryPackage(4467797248597L, "BALANCE", 4, 1);
        MemberFirstOrderSign subsidy = summaryPackage(4467797248598L, "SUBSIDY", 2, 0);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(balance, subsidy));
        when(signInSupport.countRewardLogsByPackageIds(eq(4547896799571L), any(), any(), any()))
                .thenReturn(Map.of(4467797248597L, 0L, 4467797248598L, 1L));

        SignInChanceSummaryResult result = service.summaryChance(4547896799571L);

        assertEquals(5, result.getRemainingChance());
        assertEquals(3, result.getZones().size());
        assertEquals("BALANCE", result.getZones().get(0).getAccount());
        assertEquals("COMMISSION", result.getZones().get(1).getAccount());
        assertEquals("SUBSIDY", result.getZones().get(2).getAccount());
        SignInZoneChanceResult balanceZone = result.getZones().get(0);
        assertEquals("余额", balanceZone.getLabel());
        assertEquals(3, balanceZone.getRemainingChance());
        assertEquals(1, balanceZone.getTodayRemainingChance());
        assertFalse(balanceZone.getShowOneClick());
        SignInZoneChanceResult commissionZone = result.getZones().get(1);
        assertEquals("佣金", commissionZone.getLabel());
        assertEquals(0, commissionZone.getRemainingChance());
        assertEquals(0, commissionZone.getTodayRemainingChance());
        SignInZoneChanceResult subsidyZone = result.getZones().get(2);
        assertEquals("补贴券", subsidyZone.getLabel());
        assertEquals(2, subsidyZone.getRemainingChance());
        assertEquals(0, subsidyZone.getTodayRemainingChance());
        assertEquals("一键签到", result.getOneClickButtonText());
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

    private static MemberFirstOrderSign activePackage(Long id, String actualAccount) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(id);
        sign.setUserId(836031825L);
        sign.setOrderId(1207111310L);
        sign.setStatus("ACTIVE");
        sign.setTotalSignTimes(24);
        sign.setSignedTimes(0);
        sign.setTotalBalanceAmount(new BigDecimal("93.00"));
        sign.setGrantedBalance(BigDecimal.ZERO);
        sign.setActualAccount(actualAccount);
        sign.setCreateTime(new Date());
        return sign;
    }

    private static MemberFirstOrderSign summaryPackage(Long id, String actualAccount, int total, int used) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(id);
        sign.setUserId(836031825L);
        sign.setOrderId(565412099846994L);
        sign.setStatus("ACTIVE");
        sign.setTotalSignTimes(total);
        sign.setSignedTimes(used);
        sign.setActualAccount(actualAccount);
        sign.setCreateTime(new Date());
        return sign;
    }
}
