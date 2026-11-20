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
import vip.ql.signin.api.result.SignInOneClickResult;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignInPackageOneClickTest {

    private static final Long USER_ID = 4547896799571L;
    private static final Long PACKAGE_ID = 106722416L;
    private static final Long ORDER_ID = 1207111310L;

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
        ReflectionTestUtils.setField(service, "self", service);
        when(signInSupport.findRoleCodesJson(USER_ID)).thenReturn("[]");
        when(signInSupport.findOneClickOverride(USER_ID)).thenReturn(null);
        when(firstOrderSignService.updateById(any())).thenReturn(true);
        when(signInSupport.findOrderNo(ORDER_ID)).thenReturn("NO1");
    }

    @Test
    void oneClick_memberOpen_useTodayRemainingDrawsTwice() {
        stubRules(true, true, 1);
        stubActivePackage(2, 0);
        when(signInSupport.countRewardLogsByPackageId(eq(USER_ID), eq(PACKAGE_ID), any(), any()))
                .thenReturn(0L, 1L);

        SignInOneClickResult result = service.oneClick(USER_ID, "BALANCE");

        assertEquals("BALANCE", result.getAccount());
        assertEquals(2, result.getDrawnCount());
        verify(signInSupport, times(2)).creditBalance(eq(USER_ID), any(), eq(ORDER_ID), eq("NO1"), eq(PACKAGE_ID));
    }

    @Test
    void oneClick_identityOff_overrideAllow_canDraw() {
        stubRules(false, true, 1);
        when(signInSupport.findOneClickOverride(USER_ID)).thenReturn("ALLOW");
        stubActivePackage(1, 0);
        when(signInSupport.countRewardLogsByPackageId(eq(USER_ID), eq(PACKAGE_ID), any(), any()))
                .thenReturn(0L);

        SignInOneClickResult result = service.oneClick(USER_ID, "BALANCE");

        assertEquals(1, result.getDrawnCount());
        verify(signInSupport).creditBalance(eq(USER_ID), any(), eq(ORDER_ID), eq("NO1"), eq(PACKAGE_ID));
    }

    @Test
    void oneClick_identityOn_overrideDeny_rejects() {
        stubRules(true, true, 1);
        when(signInSupport.findOneClickOverride(USER_ID)).thenReturn("DENY");

        CommonException ex = assertThrows(CommonException.class, () -> service.oneClick(USER_ID, "BALANCE"));
        assertEquals("暂不支持一键签到", ex.getMessage());
    }

    @Test
    void oneClick_identityOff_noOverride_rejects() {
        stubRules(false, true, 1);

        CommonException ex = assertThrows(CommonException.class, () -> service.oneClick(USER_ID, "BALANCE"));
        assertEquals("暂不支持一键签到", ex.getMessage());
    }

    @Test
    void oneClick_batchOne_drawsOnceWhenTodayRemainingIsThree() {
        stubRules(true, false, 1);
        stubActivePackage(3, 0);
        when(signInSupport.countRewardLogsByPackageId(eq(USER_ID), eq(PACKAGE_ID), any(), any()))
                .thenReturn(0L);

        SignInOneClickResult result = service.oneClick(USER_ID, "BALANCE");

        assertEquals(1, result.getDrawnCount());
        verify(signInSupport, times(1)).creditBalance(eq(USER_ID), any(), eq(ORDER_ID), eq("NO1"), eq(PACKAGE_ID));
    }

    @Test
    void oneClick_secondDrawThrows_keepsFirstSuccess() {
        stubRules(true, true, 1);
        stubActivePackage(2, 0);
        when(signInSupport.countRewardLogsByPackageId(eq(USER_ID), eq(PACKAGE_ID), any(), any()))
                .thenReturn(0L, 2L);

        SignInOneClickResult result = service.oneClick(USER_ID, "BALANCE");

        assertEquals(1, result.getDrawnCount());
        assertTrue(result.getTotalGain().compareTo(BigDecimal.ZERO) > 0);
        verify(firstOrderSignService, times(1)).updateById(any());
        verify(signInSupport, times(1)).creditBalance(eq(USER_ID), any(), eq(ORDER_ID), eq("NO1"), eq(PACKAGE_ID));
    }

    @Test
    void summaryChance_showOneClickSameOnAllZones() {
        stubRules(true, true, 1);
        stubActivePackage(2, 0);

        SignInChanceSummaryResult result = service.summaryChance(USER_ID);

        assertEquals(3, result.getZones().size());
        assertTrue(result.getZones().stream().allMatch(z -> Boolean.TRUE.equals(z.getShowOneClick())));
    }

    private void stubRules(boolean memberOpen, boolean useTodayRemaining, int batch) {
        SignInRules rules = payoutRules();
        rules.setOneClickMember(memberOpen);
        rules.setOneClickPromoter(false);
        rules.setOneClickStation(false);
        rules.setOneClickUseTodayRemaining(useTodayRemaining);
        rules.setOneClickBatchCount(batch);
        when(signInSupport.getRules()).thenReturn(rules);
    }

    private void stubActivePackage(int dailySnapshot, int usedToday) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(PACKAGE_ID);
        sign.setUserId(836031825L);
        sign.setOrderId(ORDER_ID);
        sign.setStatus("ACTIVE");
        sign.setTotalSignTimes(24);
        sign.setSignedTimes(0);
        sign.setTotalBalanceAmount(new BigDecimal("93.00"));
        sign.setGrantedBalance(BigDecimal.ZERO);
        sign.setActualAccount("BALANCE");
        sign.setDailySignTimesSnapshot(dailySnapshot);
        sign.setCreateTime(new Date());
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        when(signInSupport.countRewardLogsByPackageIds(eq(USER_ID), any(), any(), any()))
                .thenReturn(Map.of(PACKAGE_ID, (long) usedToday));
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
}
