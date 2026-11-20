package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.param.GrantSignPackageParam;
import vip.ql.signin.api.result.SignInResult;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 签到拆账与并发锁约定：签到只发余额红包，不再入账抵扣券。
 */
class SignInPackageSplitCreditTest {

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
    }

    @Test
    void grantPackage_setsTotalVoucherAmountZero_ignoresVoucherRatio() {
        SignInRules rules = new SignInRules();
        rules.setDefaultBalanceRatio(93);
        rules.setDefaultVoucherRatio(7);
        rules.setDefaultSignTimes(24);
        when(signInSupport.getRules()).thenReturn(rules);
        when(firstOrderSignService.count(any())).thenReturn(0L);
        when(firstOrderSignService.save(any(MemberFirstOrderSign.class))).thenReturn(true);

        GrantSignPackageParam param = new GrantSignPackageParam();
        param.setTenantId("-1");
        param.setBuyerUserId(245524119L);
        param.setOrderId(1207111310L);
        param.setProductId(1051831597L);
        param.setPayAmount(new BigDecimal("100.00"));
        param.setBalanceRatio(93);
        param.setVoucherRatio(7);
        param.setSignTimes(24);

        service.grantPackage(param);

        ArgumentCaptor<MemberFirstOrderSign> captor = ArgumentCaptor.forClass(MemberFirstOrderSign.class);
        verify(firstOrderSignService).save(captor.capture());
        MemberFirstOrderSign saved = captor.getValue();
        assertEquals(0, saved.getTotalVoucherAmount().compareTo(BigDecimal.ZERO));
        assertEquals(0, saved.getGrantedVoucher().compareTo(BigDecimal.ZERO));
        assertEquals(0, saved.getTotalBalanceAmount().compareTo(new BigDecimal("93.00")));
    }

    @Test
    void grantPackage_duplicateKeyOnSave_isIdempotent() {
        SignInRules rules = new SignInRules();
        rules.setDefaultBalanceRatio(93);
        rules.setDefaultSignTimes(24);
        when(signInSupport.getRules()).thenReturn(rules);
        when(firstOrderSignService.count(any())).thenReturn(0L);
        when(firstOrderSignService.save(any(MemberFirstOrderSign.class)))
                .thenThrow(new DuplicateKeyException("duplicate (order_id, product_id, experience_seq)"));

        GrantSignPackageParam param = new GrantSignPackageParam();
        param.setTenantId("-1");
        param.setBuyerUserId(245524119L);
        param.setOrderId(1207111310L);
        param.setProductId(1051831597L);
        param.setPayAmount(new BigDecimal("100.00"));
        param.setExperienceSeq(1);
        param.setBalanceRatio(93);
        param.setSignTimes(24);

        assertDoesNotThrow(() -> service.grantPackage(param));
        verify(firstOrderSignService).save(any(MemberFirstOrderSign.class));
    }

    @Test
    void signIn_locksActiveGrantWithForUpdate() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        rules.setLastDayPayoutRemain(true);
        SignInRules.LotteryTier tier = new SignInRules.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(100);
        rules.setLotteryTiers(List.of(tier));
        when(signInSupport.getRules()).thenReturn(rules);
        when(signInSupport.countRewardLogs(any(), any(), any(), any())).thenReturn(0L);
        when(signInSupport.findOrderNo(any())).thenReturn("NO1");

        ArgumentCaptor<Wrapper<MemberFirstOrderSign>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        when(firstOrderSignService.list(wrapperCaptor.capture())).thenReturn(List.of());

        assertThrows(CommonException.class, () -> service.signIn(4547896799571L));
        assertTrue(wrapperCaptor.getValue().getSqlSegment().contains("FOR UPDATE"));
        assertFalse(wrapperCaptor.getValue().getSqlSegment().contains("LIMIT 1"));
    }

    @Test
    void signIn_creditsBalanceOnly_neverCreditsVoucher() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        rules.setLastDayPayoutRemain(false);
        SignInRules.LotteryTier tier = new SignInRules.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(100);
        rules.setLotteryTiers(List.of(tier));
        when(signInSupport.getRules()).thenReturn(rules);
        when(signInSupport.countRewardLogs(any(), any(), any(), any())).thenReturn(0L);
        when(signInSupport.findOrderNo(1207111310L)).thenReturn("NO1");

        // 历史包即使仍有 totalVoucherAmount，签到也不得再入账抵扣券
        MemberFirstOrderSign sign = packageSign(new BigDecimal("93.00"), new BigDecimal("7.00"),
                BigDecimal.ZERO, BigDecimal.ZERO);
        sign.setUserId(836031825L);
        sign.setOrderId(1207111310L);
        sign.setTotalSignTimes(10);
        sign.setSignedTimes(0);
        sign.setStatus("ACTIVE");
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(sign));
        when(firstOrderSignService.updateById(any())).thenReturn(true);

        SignInResult result = service.signIn(4547896799571L);
        assertEquals(1, result.getSignedTimes());
        assertFalse(result.getCompleted());
        assertEquals(0, result.getVoucherGain().compareTo(BigDecimal.ZERO));
        assertEquals(0, sign.getGrantedVoucher().compareTo(BigDecimal.ZERO));
        verify(signInSupport).creditBalance(eq(4547896799571L), any(), eq(1207111310L), eq("NO1"), any());
        verify(signInSupport, never()).creditVoucher(any(), any());
    }

    @Test
    void signIn_secondDrawSameDaySelectsNextActivePackage() {
        SignInRules rules = dailyLimitOneRules();
        when(signInSupport.getRules()).thenReturn(rules);
        when(signInSupport.findOrderNo(any())).thenReturn("NO1");
        when(firstOrderSignService.updateById(any())).thenReturn(true);

        MemberFirstOrderSign pkgA = activePackage(33226310432L, 565412099846994L, new Date(3_000L));
        MemberFirstOrderSign pkgB = activePackage(33226310433L, 565412099846994L, new Date(2_000L));
        MemberFirstOrderSign pkgC = activePackage(33226310434L, 565412099846994L, new Date(1_000L));
        when(firstOrderSignService.list(any(Wrapper.class))).thenReturn(List.of(pkgA, pkgB, pkgC));
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(33226310432L), any(), any()))
                .thenReturn(0L, 1L);
        when(signInSupport.countRewardLogsByPackageId(eq(4547896799571L), eq(33226310433L), any(), any()))
                .thenReturn(0L);

        SignInResult first = service.signIn(4547896799571L);
        assertEquals(33226310432L, pkgA.getId());
        assertEquals(1, first.getSignedTimes());
        verify(signInSupport).creditBalance(eq(4547896799571L), any(), eq(565412099846994L), eq("NO1"), eq(33226310432L));

        SignInResult second = service.signIn(4547896799571L);
        assertEquals(1, second.getSignedTimes());
        verify(signInSupport).creditBalance(eq(4547896799571L), any(), eq(565412099846994L), eq("NO1"), eq(33226310433L));
        verify(signInSupport, never()).creditBalance(eq(4547896799571L), any(), any(), any(), eq(33226310434L));
        verify(firstOrderSignService, times(2)).updateById(any());
    }

    private static SignInRules dailyLimitOneRules() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(1);
        rules.setLastDayPayoutRemain(false);
        SignInRules.LotteryTier tier = new SignInRules.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(100);
        rules.setLotteryTiers(List.of(tier));
        return rules;
    }

    private static MemberFirstOrderSign activePackage(Long id, Long orderId, Date createTime) {
        MemberFirstOrderSign sign = packageSign(new BigDecimal("93.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO);
        sign.setId(id);
        sign.setUserId(836031825L);
        sign.setOrderId(orderId);
        sign.setTotalSignTimes(10);
        sign.setSignedTimes(0);
        sign.setStatus("ACTIVE");
        sign.setCreateTime(createTime);
        sign.setActualAccount("BALANCE");
        return sign;
    }

    private static MemberFirstOrderSign packageSign(BigDecimal totalBalance, BigDecimal totalVoucher,
                                                    BigDecimal grantedBalance, BigDecimal grantedVoucher) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setTotalBalanceAmount(totalBalance);
        sign.setTotalVoucherAmount(totalVoucher);
        sign.setGrantedBalance(grantedBalance);
        sign.setGrantedVoucher(grantedVoucher);
        return sign;
    }
}
