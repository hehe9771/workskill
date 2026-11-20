package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberUserExtFreezeTest {

    private MemberUserExtMapper mapper;
    private MemberBalanceLogService balanceLogService;
    private MemberRefundFundLogService refundFundLogService;
    private MemberUserExtServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(MemberUserExtMapper.class);
        balanceLogService = mock(MemberBalanceLogService.class);
        refundFundLogService = mock(MemberRefundFundLogService.class);
        service = new MemberUserExtServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "memberBalanceLogService", balanceLogService);
        ReflectionTestUtils.setField(service, "memberRefundFundLogService", refundFundLogService);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", mock(MemberClientUserMapper.class));
        MemberUserExt ext = account();
        when(mapper.selectById(1001L)).thenReturn(ext);
        when(mapper.selectByIdForUpdate(1001L)).thenReturn(ext);
    }

    @Test
    void freezeBalanceWritesNegativeLedgerWithRequestedScene() {
        when(mapper.freezeBalance(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.freezeBalance(1001L, new BigDecimal("15.00"), "WITHDRAW",
                10L, "WD-10", "BIZ-10", "提现冻结");

        verify(mapper).selectByIdForUpdate(1001L);
        verify(mapper).freezeBalance(1001L, new BigDecimal("15.00"));
        verify(balanceLogService).appendLog(1001L, "tenant-1", "WITHDRAW",
                new BigDecimal("-15.00"), new BigDecimal("85.00"),
                "余额提现", "提现冻结", 10L, "WD-10", "BIZ-10");
    }

    @Test
    void freezeBalanceFailureThrowsWithoutLedger() {
        when(mapper.freezeBalance(1001L, new BigDecimal("150.00"))).thenReturn(0);

        CommonException exception = assertThrows(CommonException.class,
                () -> service.freezeBalance(1001L, new BigDecimal("150.00"), "WITHDRAW",
                        10L, "WD-10", "BIZ-10", "提现冻结"));

        assertTrue(exception.getMessage().contains("余额不足"));
        verify(balanceLogService, never()).appendLog(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    void unfreezeBalanceWritesPositiveLedger() {
        when(mapper.unfreezeBalance(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.unfreezeBalance(1001L, new BigDecimal("15.00"), "WITHDRAW",
                10L, "WD-10", "BIZ-10", "提现解冻");

        verify(balanceLogService).appendLog(1001L, "tenant-1", "WITHDRAW",
                new BigDecimal("15.00"), new BigDecimal("115.00"),
                "余额提现", "提现解冻", 10L, "WD-10", "BIZ-10");
    }

    @Test
    void captureOrderBalanceHold_writesConsumeAndClearsFrozen() {
        when(balanceLogService.exists(1001L, "CONSUME", "1015-BAL-CAP")).thenReturn(false);
        when(mapper.confirmFrozenBalance(1001L, new BigDecimal("10000.00"))).thenReturn(1);
        MemberUserExt ext = account();
        ext.setBalance(BigDecimal.ZERO);
        ext.setBalanceFrozen(new BigDecimal("10000.00"));
        when(mapper.selectByIdForUpdate(1001L)).thenReturn(ext);

        service.captureOrderBalanceHold(1001L, new BigDecimal("10000.00"), 1015L, "NO-1",
                "1015-BAL-CAP", "订单支付-NO-1");

        verify(mapper).confirmFrozenBalance(1001L, new BigDecimal("10000.00"));
        verify(balanceLogService).appendLog(eq(1001L), eq("tenant-1"), eq("CONSUME"),
                eq(new BigDecimal("-10000.00")), eq(BigDecimal.ZERO), eq("商城下单"),
                eq("订单支付-NO-1"), eq(1015L), eq("NO-1"), eq("1015-BAL-CAP"));
    }

    @Test
    void captureOrderBalanceHold_withoutFrozen_doesNotWriteConsume() {
        when(balanceLogService.exists(1001L, "CONSUME", "1015-BAL-CAP")).thenReturn(false);
        MemberUserExt ext = account();
        ext.setBalanceFrozen(BigDecimal.ZERO);
        when(mapper.selectByIdForUpdate(1001L)).thenReturn(ext);

        service.captureOrderBalanceHold(1001L, new BigDecimal("10000.00"), 1015L, "NO-1",
                "1015-BAL-CAP", "订单支付-NO-1");

        verify(mapper, never()).confirmFrozenBalance(any(), any());
    }

    @Test
    void confirmFrozenBalanceWritesZeroLedgerWithoutChangingAvailableBalance() {
        when(mapper.confirmFrozenBalance(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.confirmFrozenBalance(1001L, new BigDecimal("15.00"), "WITHDRAW_CONFIRM",
                10L, "WD-10", "BIZ-10", "提现确认");

        verify(mapper).confirmFrozenBalance(1001L, new BigDecimal("15.00"));
        verify(balanceLogService).appendLog(1001L, "tenant-1", "WITHDRAW_CONFIRM",
                BigDecimal.ZERO, new BigDecimal("100.00"),
                "提现确认划走", "提现确认", 10L, "WD-10", "BIZ-10");
    }

    @Test
    void freezeRefundCreditWritesNegativeLedger() {
        when(mapper.freezeRefundCredit(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.freezeRefundCredit(1001L, new BigDecimal("15.00"), "WITHDRAW",
                10L, "WD-10", "BIZ-10", "退款金冻结");

        verify(refundFundLogService).appendLog(1001L, "tenant-1", 0, "WITHDRAW",
                new BigDecimal("-15.00"), new BigDecimal("45.00"),
                "提现", "退款金冻结", 10L, "WD-10", "BIZ-10", null);
    }

    @Test
    void unfreezeRefundCreditFailureThrowsWithoutLedger() {
        when(mapper.unfreezeRefundCredit(1001L, new BigDecimal("25.00"))).thenReturn(0);

        CommonException exception = assertThrows(CommonException.class,
                () -> service.unfreezeRefundCredit(1001L, new BigDecimal("25.00"), "WITHDRAW",
                        10L, "WD-10", "BIZ-10", "退款金解冻"));

        assertTrue(exception.getMessage().contains("冻结金额不足"));
        verify(refundFundLogService, never()).appendLog(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void confirmFrozenRefundCreditWritesZeroLedgerWithoutChangingRefundCredit() {
        when(mapper.confirmFrozenRefundCredit(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.confirmFrozenRefundCredit(1001L, new BigDecimal("15.00"), "WITHDRAW_CONFIRM",
                10L, "WD-10", "BIZ-10", "退款金确认");

        verify(mapper).confirmFrozenRefundCredit(1001L, new BigDecimal("15.00"));
        verify(refundFundLogService).appendLog(1001L, "tenant-1", 0, "WITHDRAW_CONFIRM",
                BigDecimal.ZERO, new BigDecimal("60.00"),
                "提现确认划走", "退款金确认", 10L, "WD-10", "BIZ-10", null);
    }

    @Test
    void secondFreezeRefundCreditWithSameSceneAndBizIdSkipsMapper() {
        when(refundFundLogService.exists("WITHDRAW", "BIZ-10")).thenReturn(false, true);
        when(mapper.freezeRefundCredit(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.freezeRefundCredit(1001L, new BigDecimal("15.00"), "WITHDRAW",
                10L, "WD-10", "BIZ-10", "退款金冻结");
        service.freezeRefundCredit(1001L, new BigDecimal("15.00"), "WITHDRAW",
                10L, "WD-10", "BIZ-10", "退款金冻结");

        verify(mapper, times(1)).freezeRefundCredit(1001L, new BigDecimal("15.00"));
    }

    @Test
    void secondBalanceFreezeWithSameSceneAndBizIdButDifferentOrderIdsSkipsMapper() {
        when(balanceLogService.exists(1001L, "WITHDRAW", "BIZ-10")).thenReturn(false, true);
        when(mapper.freezeBalance(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.freezeBalance(1001L, new BigDecimal("15.00"), "WITHDRAW",
                10L, "WD-10", "BIZ-10", "提现冻结");
        service.freezeBalance(1001L, new BigDecimal("15.00"), "WITHDRAW",
                11L, "WD-11", "BIZ-10", "提现冻结");

        verify(mapper, times(1)).freezeBalance(1001L, new BigDecimal("15.00"));
    }

    @Test
    void secondConfirmFrozenBalanceWithSameBusinessKeySkipsMapper() {
        when(balanceLogService.exists(1001L, "WITHDRAW_CONFIRM", "BIZ-10")).thenReturn(false, true);
        when(mapper.confirmFrozenBalance(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.confirmFrozenBalance(1001L, new BigDecimal("15.00"), "WITHDRAW_CONFIRM",
                10L, "WD-10", "BIZ-10", "提现确认");
        service.confirmFrozenBalance(1001L, new BigDecimal("15.00"), "WITHDRAW_CONFIRM",
                10L, "WD-10", "BIZ-10", "提现确认");

        verify(mapper, times(1)).confirmFrozenBalance(1001L, new BigDecimal("15.00"));
    }

    @Test
    void unfreezeRefundCreditUsesRejectSceneDespiteExistingWithdrawLog() {
        when(refundFundLogService.exists("WITHDRAW", "BIZ-10")).thenReturn(true);
        when(refundFundLogService.exists("WITHDRAW_REJECT", "BIZ-10")).thenReturn(false);
        when(mapper.unfreezeRefundCredit(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.unfreezeRefundCredit(1001L, new BigDecimal("15.00"), "WITHDRAW_REJECT",
                10L, "WD-10", "BIZ-10", "退款金解冻");

        verify(mapper).unfreezeRefundCredit(1001L, new BigDecimal("15.00"));
    }

    @Test
    void sameBizIdCreditsBothUsersOnceEach() {
        MemberUserExt first = account();
        MemberUserExt second = account();
        second.setId(2002L);
        second.setBalance(new BigDecimal("5.00"));
        when(mapper.selectById(1001L)).thenReturn(first);
        when(mapper.selectById(2002L)).thenReturn(second);
        when(mapper.selectByIdForUpdate(1001L)).thenReturn(first);
        when(mapper.selectByIdForUpdate(2002L)).thenReturn(second);
        when(balanceLogService.exists(1001L, "ADJUST", "req-1")).thenReturn(false, true);
        when(balanceLogService.exists(2002L, "ADJUST", "req-1")).thenReturn(false);
        when(mapper.creditBalance(1001L, new BigDecimal("3.00"))).thenReturn(1);
        when(mapper.creditBalance(2002L, new BigDecimal("3.00"))).thenReturn(1);

        service.creditBalancePlain(1001L, new BigDecimal("3.00"), "ADJUST", 1L, "NO-1", "入账", "req-1");
        service.creditBalancePlain(1001L, new BigDecimal("3.00"), "ADJUST", 1L, "NO-1", "入账", "req-1");
        service.creditBalancePlain(2002L, new BigDecimal("3.00"), "ADJUST", 1L, "NO-1", "入账", "req-1");

        verify(mapper, times(1)).creditBalance(1001L, new BigDecimal("3.00"));
        verify(mapper, times(1)).creditBalance(2002L, new BigDecimal("3.00"));
    }

    private static MemberUserExt account() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1001L);
        ext.setTenantId("tenant-1");
        ext.setBalance(new BigDecimal("100.00"));
        ext.setBalanceFrozen(new BigDecimal("20.00"));
        ext.setRefundCredit(new BigDecimal("60.00"));
        ext.setRefundCreditFrozen(new BigDecimal("20.00"));
        return ext;
    }
}
