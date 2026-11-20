package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.points.service.MemberPointsLogService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberUserExtVoucherGrantTest {

    private MemberUserExtMapper mapper;
    private MemberClientUserMapper clientUserMapper;
    private MemberVoucherLogService voucherLogService;
    private MemberUserExtServiceImpl service;
    private MemberUserExt ext;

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

        ext = new MemberUserExt();
        ext.setId(1L);
        ext.setTenantId("tenant-1");
        ext.setVoucherBalance(new BigDecimal("10.00"));
        when(mapper.selectById(1L)).thenReturn(ext);
        when(mapper.selectByIdForUpdate(1L)).thenReturn(ext);
    }

    private MemberClientUser clientUserWithCid(Integer cid) {
        MemberClientUser user = new MemberClientUser();
        user.setId(1L);
        user.setCid(cid);
        return user;
    }

    @Test
    void grantVoucherCreditsAndAppendsPositiveLog() {
        when(mapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(mapper.creditVoucherBalance(1L, new BigDecimal("7.00"))).thenReturn(1);
        when(clientUserMapper.selectById(1L)).thenReturn(clientUserWithCid(88));
        when(voucherLogService.existsGrant(1L, 1L)).thenReturn(false);

        service.grantVoucherForOrder(1L, new BigDecimal("7.00"), 1L, "NO1", 1L, "订单发放");

        verify(mapper).creditVoucherBalance(1L, new BigDecimal("7.00"));
        verify(voucherLogService).appendLog(eq(1L), any(), eq(88),
                eq("ORDER_GRANT"), eq(new BigDecimal("7.00")), any(), any(), any(),
                eq(1L), eq("NO1"), eq(1L), isNull(), isNull());
    }

    @Test
    void grantVoucherSkipsWhenExists() {
        when(voucherLogService.existsGrant(1L, 1L)).thenReturn(true);
        service.grantVoucherForOrder(1L, new BigDecimal("7.00"), 1L, "NO1", 1L, "订单发放");
        verify(mapper, never()).creditVoucherBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void clawbackDebitsMinOfAmountAndBalance() {
        ext.setVoucherBalance(new BigDecimal("2.00"));
        when(mapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(voucherLogService.existsClawback(1L, 1L)).thenReturn(false);
        when(mapper.debitVoucherBalance(1L, new BigDecimal("2.00"))).thenReturn(1);

        BigDecimal actual = service.clawbackVoucherGrant(1L, new BigDecimal("7.00"),
                1L, "NO1", 1L, 1L, "退款扣回");
        assertEquals(0, new BigDecimal("2.00").compareTo(actual));
        verify(voucherLogService).appendLog(eq(1L), any(), any(), eq("REFUND_CLAWBACK"),
                eq(new BigDecimal("-2.00")), any(), any(), any(), eq(1L), eq("NO1"), eq(1L), eq(1L), isNull());
    }
}
