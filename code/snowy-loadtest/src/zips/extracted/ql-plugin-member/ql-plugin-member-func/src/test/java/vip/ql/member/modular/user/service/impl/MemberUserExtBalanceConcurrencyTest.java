package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.points.service.MemberPointsLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.param.MemberUserAdjustBalanceParam;
import vip.ql.member.modular.user.param.MemberUserAdjustPointsParam;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberUserExtBalanceConcurrencyTest {

    private MemberUserExtMapper mapper;
    private MemberBalanceLogService balanceLogService;
    private MemberPointsLogService pointsLogService;
    private MemberUserExtServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(MemberUserExtMapper.class);
        balanceLogService = mock(MemberBalanceLogService.class);
        pointsLogService = mock(MemberPointsLogService.class);
        service = new MemberUserExtServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "memberBalanceLogService", balanceLogService);
        ReflectionTestUtils.setField(service, "memberPointsLogService", pointsLogService);
        MemberUserExt ext = account();
        when(mapper.selectById(1001L)).thenReturn(ext);
        when(mapper.selectByIdForUpdate(1001L)).thenReturn(ext);
    }

    @Test
    void consumeBalanceSkipsDebitWhenOrderAlreadyConsumed() {
        when(balanceLogService.count(any())).thenReturn(1L, 0L);

        service.consumeBalanceForOrder(1001L, new BigDecimal("15000.00"), 1L, "NO-1", "订单支付-NO-1");

        verify(mapper).selectByIdForUpdate(1001L);
        verify(balanceLogService, times(2)).count(any());
        verify(mapper, never()).debitBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(balanceLogService, never()).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void consumeBalanceRedebitsAfterRefundOnCombinedPayRetry() {
        // 组合支付退款后重试：CONSUME=1、REFUND=1，净消耗为 0，必须重新扣款
        when(balanceLogService.count(any())).thenReturn(1L, 1L);
        when(mapper.debitBalance(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.consumeBalanceForOrder(1001L, new BigDecimal("15.00"), 1L, "NO-1", "订单支付-NO-1");

        verify(mapper).debitBalance(1001L, new BigDecimal("15.00"));
        verify(balanceLogService).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void consumeBalanceDebitsWhenNoConsumeLog() {
        when(balanceLogService.count(any())).thenReturn(0L);
        when(mapper.debitBalance(1001L, new BigDecimal("15.00"))).thenReturn(1);

        service.consumeBalanceForOrder(1001L, new BigDecimal("15.00"), 1L, "NO-1", "订单支付-NO-1");

        InOrder order = inOrder(mapper, balanceLogService);
        order.verify(mapper).selectByIdForUpdate(1001L);
        order.verify(balanceLogService).count(any());
        order.verify(mapper).debitBalance(1001L, new BigDecimal("15.00"));
    }

    @Test
    void refundChecksIdempotencyAfterTakingTheAccountLock() {
        when(mapper.creditBalance(1001L, new BigDecimal("20.00"))).thenReturn(1);

        service.refundBalanceForOrder(1001L, new BigDecimal("20.00"), 1L, "NO-1", "退款");

        InOrder order = inOrder(mapper, balanceLogService);
        order.verify(mapper).selectByIdForUpdate(1001L);
        order.verify(balanceLogService).count(any());
        order.verify(mapper).creditBalance(1001L, new BigDecimal("20.00"));
    }

    @Test
    void negativeAdjustmentUsesConditionalDatabaseDebit() {
        when(mapper.debitBalance(1001L, new BigDecimal("15.00"))).thenReturn(1);
        MemberUserAdjustBalanceParam param = new MemberUserAdjustBalanceParam();
        param.setUserId(1001L);
        param.setAmount(new BigDecimal("-15.00"));

        service.adjustBalance(param);

        verify(mapper).debitBalance(1001L, new BigDecimal("15.00"));
    }

    @Test
    void pointsAdjustmentUsesConditionalDatabaseIncrement() {
        when(mapper.adjustPoints(1001L, -10)).thenReturn(1);
        MemberUserAdjustPointsParam param = new MemberUserAdjustPointsParam();
        param.setUserId(1001L);
        param.setPointsChange(-10);

        service.adjustPoints(param);

        verify(mapper).adjustPoints(1001L, -10);
    }

    private static MemberUserExt account() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1001L);
        ext.setTenantId("tenant-1");
        ext.setBalance(new BigDecimal("100.00"));
        ext.setPoints(100);
        return ext;
    }
}
