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
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.result.SignInResult;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.api.support.LotteryCreditSupport;
import vip.ql.signin.api.support.SignInDrawAmountPolicy;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.mapper.LegacyYzBalanceMapper;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.function.IntSupplier;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignInPackageDrawAmountTest {

    private static final long USER_ID = 4547896799571L;
    private static final long PACKAGE_ID = 106722416L;
    private static final long ORDER_ID = 1207111310L;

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
        when(signInSupport.getRules()).thenReturn(tierRules());
        when(signInSupport.findOrderNo(ORDER_ID)).thenReturn("NO1");
        when(signInSupport.countRewardLogsByPackageId(eq(USER_ID), eq(PACKAGE_ID), any(), any()))
                .thenReturn(0L);
        when(firstOrderSignService.updateById(any())).thenReturn(true);
    }

    @Test
    void signIn_usesPositionWeight_ignoresLotteryTier() {
        MemberFirstOrderSign sign = packageOf(new BigDecimal("10.00"), BigDecimal.ZERO, 4, 0);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        ReflectionTestUtils.setField(service, "drawBasisPointSupplier", (IntSupplier) () -> 10000);

        SignInResult result = service.signIn(USER_ID);

        assertAmount("1.65", result.getBalanceGain());
        assertEquals(1, result.getSignedTimes());
        assertEquals("ACTIVE", sign.getStatus());
        assertEquals(1, sign.getSignedTimes());
        assertAmount("1.65", sign.getGrantedBalance());
        ArgumentCaptor<BigDecimal> amount = ArgumentCaptor.forClass(BigDecimal.class);
        verify(signInSupport).creditBalance(eq(USER_ID), amount.capture(), eq(ORDER_ID), eq("NO1"), eq(PACKAGE_ID));
        assertAmount("1.65", amount.getValue());
    }

    @Test
    void signIn_lastDrawCompletesAndClearsRemain() {
        MemberFirstOrderSign sign = packageOf(new BigDecimal("10.00"), new BigDecimal("6.46"), 4, 3);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        ReflectionTestUtils.setField(service, "drawBasisPointSupplier", (IntSupplier) () -> 10000);

        SignInResult result = service.signIn(USER_ID);

        assertAmount("3.54", result.getBalanceGain());
        assertTrue(result.getCompleted());
        assertEquals("COMPLETED", sign.getStatus());
        assertEquals(4, sign.getSignedTimes());
        assertAmount("0.00", LotteryCreditSupport.remainPool(sign));
    }

    @Test
    void historicalOverPaidPackage_paysOneCentAndKeepsTotalTimes() {
        MemberFirstOrderSign sign = packageOf(new BigDecimal("50.00"), new BigDecimal("60.00"), 10, 4);
        sign.setRuleSource("LEGACY");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));

        SignInResult result = service.signIn(USER_ID);

        assertAmount("0.01", result.getBalanceGain());
        assertEquals(5, result.getSignedTimes());
        assertEquals(10, result.getTotalSignTimes());
        assertEquals(10, sign.getTotalSignTimes());
        assertEquals("ACTIVE", sign.getStatus());
        assertAmount("60.01", sign.getGrantedBalance());
        ArgumentCaptor<BigDecimal> amount = ArgumentCaptor.forClass(BigDecimal.class);
        verify(signInSupport).creditBalance(eq(USER_ID), amount.capture(), eq(ORDER_ID), eq("NO1"), eq(PACKAGE_ID));
        assertAmount("0.01", amount.getValue());
    }

    @Test
    void amountOverPaidPackage_paysOneCentInsteadOfRefusing() {
        MemberFirstOrderSign sign = packageOf(new BigDecimal("50.00"), new BigDecimal("60.00"), 10, 4);
        sign.setRuleSource("PRODUCT");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));

        SignInResult result = service.signIn(USER_ID);

        assertAmount("0.01", result.getBalanceGain());
        assertEquals(5, result.getSignedTimes());
        assertEquals(10, sign.getTotalSignTimes());
    }

    @Test
    void countOverPackageIsSkippedAndAmountOverUserDrawsOneCent() {
        MemberFirstOrderSign overCount = packageOf(new BigDecimal("20.00"), new BigDecimal("40.00"), 8, 12);
        overCount.setId(1L);
        overCount.setRuleSource("PRODUCT");
        overCount.setCreateTime(new Date(System.currentTimeMillis() - 86_400_000L));
        MemberFirstOrderSign pending = packageOf(new BigDecimal("20.00"), new BigDecimal("10.00"), 10, 0);
        pending.setId(2L);
        pending.setRuleSource("PRODUCT");
        pending.setCreateTime(new Date());
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(pending, overCount));
        when(signInSupport.countRewardLogsByPackageId(eq(USER_ID), eq(2L), any(), any())).thenReturn(0L);

        SignInResult result = service.signIn(USER_ID);

        assertAmount("0.01", result.getBalanceGain());
        assertEquals(1, pending.getSignedTimes());
        assertEquals(10, pending.getTotalSignTimes());
        assertEquals(12, overCount.getSignedTimes());
        assertEquals(8, overCount.getTotalSignTimes());
    }

    @Test
    void payablePackageWinsOverHistoricalOverPaidPackage() {
        MemberFirstOrderSign legacy = packageOf(new BigDecimal("50.00"), new BigDecimal("60.00"), 10, 4);
        legacy.setId(1L);
        legacy.setRuleSource("LEGACY");
        legacy.setCreateTime(new Date(System.currentTimeMillis()));
        MemberFirstOrderSign fresh = packageOf(new BigDecimal("20.00"), BigDecimal.ZERO, 6, 0);
        fresh.setId(2L);
        fresh.setRuleSource("PRODUCT");
        fresh.setCreateTime(new Date(System.currentTimeMillis() - 86_400_000L));
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(legacy, fresh));
        when(signInSupport.countRewardLogsByPackageId(eq(USER_ID), eq(2L), any(), any())).thenReturn(0L);

        SignInResult result = service.signIn(USER_ID);

        assertEquals(1, result.getSignedTimes());
        assertTrue(result.getBalanceGain().compareTo(new BigDecimal("0.01")) > 0);
        assertEquals(4, legacy.getSignedTimes());
        assertEquals(1, fresh.getSignedTimes());
    }

    @Test
    void balanceDraw_usesYunzhongWhenAlreadyOver() {
        MemberFirstOrderSign sign = packageOf(new BigDecimal("10.00"), BigDecimal.ZERO, 4, 0);
        MemberFirstOrderSign subsidy = packageOf(new BigDecimal("1000.00"), BigDecimal.ZERO, 4, 0);
        subsidy.setId(2L);
        subsidy.setActualAccount("SUBSIDY");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign, subsidy));
        ReflectionTestUtils.setField(service, "drawBasisPointSupplier", (IntSupplier) () -> 10000);
        stubYunzhong(new BigDecimal("20.00"));

        SignInResult result = service.signIn(USER_ID, "BALANCE");

        assertAmount("0.01", result.getBalanceGain());
        assertAmount("0.01", sign.getGrantedBalance());
        assertEquals(0, subsidy.getSignedTimes());
        ArgumentCaptor<BigDecimal> amount = ArgumentCaptor.forClass(BigDecimal.class);
        verify(signInSupport).creditBalance(eq(USER_ID), amount.capture(), eq(ORDER_ID), eq("NO1"), eq(PACKAGE_ID));
        assertAmount("0.01", amount.getValue());
    }

    @Test
    void balanceDraw_paysGapWhenThisDrawWouldCross() {
        MemberFirstOrderSign sign = packageOf(new BigDecimal("10.00"), BigDecimal.ZERO, 4, 0);
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        ReflectionTestUtils.setField(service, "drawBasisPointSupplier", (IntSupplier) () -> 10000);
        stubYunzhong(new BigDecimal("9.50"));

        SignInResult result = service.signIn(USER_ID, "BALANCE");

        assertAmount("0.50", result.getBalanceGain());
        assertAmount("0.50", sign.getGrantedBalance());
    }

    @Test
    void subsidyDraw_ignoresYunzhongBalance() {
        MemberFirstOrderSign sign = packageOf(new BigDecimal("10.00"), BigDecimal.ZERO, 4, 0);
        sign.setActualAccount("SUBSIDY");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        ReflectionTestUtils.setField(service, "drawBasisPointSupplier", (IntSupplier) () -> 10000);
        stubYunzhong(new BigDecimal("20.00"));

        SignInResult result = service.signIn(USER_ID, "SUBSIDY");

        assertAmount("1.65", result.getBalanceGain());
        assertAmount("1.65", sign.getGrantedSubsidy());
        assertAmount("0.00", LotteryCreditSupport.nz(sign.getGrantedBalance()));
        ArgumentCaptor<BigDecimal> amount = ArgumentCaptor.forClass(BigDecimal.class);
        verify(signInSupport).creditRewardSubsidy(eq(USER_ID), amount.capture(), eq(ORDER_ID), eq("NO1"), eq(PACKAGE_ID));
        assertAmount("1.65", amount.getValue());
        verify(signInSupport, never()).creditBalance(any(), any(), any(), any(), any());
    }

    @Test
    void commissionDraw_ignoresYunzhongBalance() {
        MemberFirstOrderSign sign = packageOf(new BigDecimal("10.00"), BigDecimal.ZERO, 4, 0);
        sign.setActualAccount("COMMISSION");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        ReflectionTestUtils.setField(service, "drawBasisPointSupplier", (IntSupplier) () -> 10000);
        stubYunzhong(new BigDecimal("20.00"));

        SignInResult result = service.signIn(USER_ID, "COMMISSION");

        assertAmount("1.65", result.getBalanceGain());
        assertAmount("1.65", sign.getGrantedCommission());
        verify(signInSupport).creditRewardCommission(eq(USER_ID), any(), eq(ORDER_ID), eq("NO1"),
                eq(PACKAGE_ID), any(), any(), any());
        verify(signInSupport, never()).creditBalance(any(), any(), any(), any(), any());
    }

    @Test
    void defaultSupplier_samplesClosedBasisRange() {
        assertEquals(8500, SignInDrawAmountPolicy.MIN_BASIS_POINT);
        assertEquals(11500, SignInDrawAmountPolicy.MAX_BASIS_POINT);
        assertDoesNotThrow(() -> SignInDrawAmountPolicy.draw(
                4, 0, new BigDecimal("10.00"), SignInDrawAmountPolicy.MIN_BASIS_POINT));
        assertDoesNotThrow(() -> SignInDrawAmountPolicy.draw(
                4, 0, new BigDecimal("10.00"), SignInDrawAmountPolicy.MAX_BASIS_POINT));
        // 闭区间端点原则上可取；几百次抽样不保证两端都出现。
        IntSupplier supplier = (IntSupplier) ReflectionTestUtils.getField(
                new SignInPackageServiceImpl(), "drawBasisPointSupplier");
        for (int i = 0; i < 400; i++) {
            int basis = supplier.getAsInt();
            assertTrue(basis >= SignInDrawAmountPolicy.MIN_BASIS_POINT
                    && basis <= SignInDrawAmountPolicy.MAX_BASIS_POINT);
            assertDoesNotThrow(() -> SignInDrawAmountPolicy.draw(4, 0, new BigDecimal("10.00"), basis));
        }
    }

    private void stubYunzhong(BigDecimal amount) {
        LegacyYzBalanceMapper mapper = mock(LegacyYzBalanceMapper.class);
        when(mapper.sumRedPacketByUserId(USER_ID)).thenReturn(amount);
        ReflectionTestUtils.setField(service, "legacyYzBalanceMapper", mapper);
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                () -> "expected " + expected + " but was " + actual);
    }

    private static SignInRules tierRules() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        rules.setLastDayPayoutRemain(false);
        SignInRules.LotteryTier tier = new SignInRules.LotteryTier();
        tier.setMultiplier(3.0);
        tier.setWeight(100);
        rules.setLotteryTiers(List.of(tier));
        return rules;
    }

    private static MemberFirstOrderSign packageOf(BigDecimal total, BigDecimal granted, int totalTimes, int signed) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(PACKAGE_ID);
        sign.setUserId(836031825L);
        sign.setOrderId(ORDER_ID);
        sign.setStatus("ACTIVE");
        sign.setActualAccount("BALANCE");
        sign.setDailySignTimesSnapshot(1);
        sign.setCreateTime(new Date());
        sign.setTotalBalanceAmount(total);
        sign.setGrantedBalance(granted);
        sign.setTotalSignTimes(totalTimes);
        sign.setSignedTimes(signed);
        return sign;
    }
}
