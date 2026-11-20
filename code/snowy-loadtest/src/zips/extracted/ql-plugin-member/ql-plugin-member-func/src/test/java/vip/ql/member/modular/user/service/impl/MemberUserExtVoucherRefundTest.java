package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.points.service.MemberPointsLogService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberUserExtVoucherRefundTest {

    private MemberUserExtMapper mapper;
    private MemberClientUserMapper clientUserMapper;
    private MemberVoucherLogService voucherLogService;
    private MemberUserExtServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(MemberUserExtMapper.class);
        clientUserMapper = mock(MemberClientUserMapper.class);
        voucherLogService = mock(MemberVoucherLogService.class);
        service = new MemberUserExtServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", clientUserMapper);
        ReflectionTestUtils.setField(service, "memberBalanceLogService", mock(MemberBalanceLogService.class));
        ReflectionTestUtils.setField(service, "memberPointsLogService", mock(MemberPointsLogService.class));
        ReflectionTestUtils.setField(service, "memberVoucherLogService", voucherLogService);
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1001L);
        ext.setTenantId("tenant-1");
        ext.setVoucherBalance(new BigDecimal("10.00"));
        when(mapper.selectById(1001L)).thenReturn(ext);
        when(mapper.selectByIdForUpdate(1001L)).thenReturn(ext);
        MemberClientUser clientUser = new MemberClientUser();
        clientUser.setId(1001L);
        clientUser.setCid(11);
        when(clientUserMapper.selectById(1001L)).thenReturn(clientUser);
    }

    @Test
    void refundVoucherNoOpWhenAmountNotPositive() {
        service.refundVoucherForOrder(1001L, BigDecimal.ZERO, 1L, "NO-1", "回补");
        service.refundVoucherForOrder(1001L, new BigDecimal("-1.00"), 1L, "NO-1", "回补");
        service.refundVoucherForOrder(1001L, null, 1L, "NO-1", "回补");

        verify(mapper, never()).creditVoucherBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(mapper, never()).selectByIdForUpdate(org.mockito.ArgumentMatchers.<Long>any());
    }

    @Test
    void refundVoucherCreditsBalanceWhenAmountPositive() {
        when(mapper.creditVoucherBalance(1001L, new BigDecimal("20.00"))).thenReturn(1);

        service.refundVoucherForOrder(1001L, new BigDecimal("20.00"), 1L, "NO-1", "订单退款回补抵扣券");

        verify(mapper).selectByIdForUpdate(1001L);
        verify(mapper).creditVoucherBalance(1001L, new BigDecimal("20.00"));
        verify(voucherLogService).appendLog(eq(1001L), any(), eq(11),
                eq("ORDER_REFUND"), eq(new BigDecimal("20.00")), any(), any(), any(),
                eq(1L), eq("NO-1"), isNull(), isNull(), isNull());
    }

    @Test
    void refundVoucherThrowsWhenCreditFails() {
        when(mapper.creditVoucherBalance(1001L, new BigDecimal("5.00"))).thenReturn(0);

        assertThrows(CommonException.class, () ->
                service.refundVoucherForOrder(1001L, new BigDecimal("5.00"), 1L, "NO-1", "回补"));
        verify(voucherLogService, never()).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), any(),
                org.mockito.ArgumentMatchers.<Long>any(), any(), org.mockito.ArgumentMatchers.<Long>any(), org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void consumeVoucherAppendsOrderPayNegativeLog() {
        when(mapper.debitVoucherBalance(1001L, new BigDecimal("3.00"))).thenReturn(1);

        service.consumeVoucherForOrder(1001L, new BigDecimal("3.00"), 1L, "NO-1", "下单抵扣");

        verify(mapper).debitVoucherBalance(1001L, new BigDecimal("3.00"));
        verify(voucherLogService).appendLog(eq(1001L), any(), eq(11),
                eq("ORDER_PAY"), eq(new BigDecimal("-3.00")), any(), any(), any(),
                eq(1L), eq("NO-1"), isNull(), isNull(), isNull());
    }
}
