package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.points.service.MemberPointsLogService;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberUserExtAdminAdjustTest {

    private MemberUserExtMapper extMapper;
    private MemberVoucherLogService voucherLogService;
    private MemberPointsLogService pointsLogService;
    private MemberRefundFundLogService refundFundLogService;
    private MemberSubsidyLogService subsidyLogService;
    private MemberUserExtServiceImpl service;

    @BeforeEach
    void setUp() {
        extMapper = mock(MemberUserExtMapper.class);
        voucherLogService = mock(MemberVoucherLogService.class);
        pointsLogService = mock(MemberPointsLogService.class);
        refundFundLogService = mock(MemberRefundFundLogService.class);
        subsidyLogService = mock(MemberSubsidyLogService.class);
        service = new MemberUserExtServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", extMapper);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", mock(MemberClientUserMapper.class));
        ReflectionTestUtils.setField(service, "memberVoucherLogService", voucherLogService);
        ReflectionTestUtils.setField(service, "memberPointsLogService", pointsLogService);
        ReflectionTestUtils.setField(service, "memberRefundFundLogService", refundFundLogService);
        ReflectionTestUtils.setField(service, "memberSubsidyLogService", subsidyLogService);
        MemberUserExt existing = new MemberUserExt();
        existing.setId(1L);
        when(extMapper.selectById(1L)).thenReturn(existing);
    }

    @Test
    void adminAdjustVoucherDecreaseFailsWhenShort() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setVoucherBalance(new BigDecimal("5.00"));
        when(extMapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(extMapper.debitVoucherBalance(1L, new BigDecimal("6.00"))).thenReturn(0);
        CommonException ex = assertThrows(CommonException.class,
                () -> service.adminAdjustVoucher(1L, new BigDecimal("-6.00"), "x", null));
        assertTrue(ex.getMessage().contains("复购券不足"));
    }

    @Test
    void adminAdjustVoucherIncreaseWritesPayMethod() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setTenantId("-1");
        ext.setVoucherBalance(new BigDecimal("1.00"));
        when(extMapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(extMapper.creditVoucherBalance(1L, new BigDecimal("2.00"))).thenReturn(1);
        service.adminAdjustVoucher(1L, new BigDecimal("2.00"), "代充", "WECHAT");
        verify(voucherLogService).appendLog(eq(1L), eq("-1"), any(), eq("ADJUST"),
                eq(new BigDecimal("2.00")), eq(new BigDecimal("3.00")), any(), eq("代充"),
                isNull(), isNull(), isNull(), isNull(), eq("WECHAT"));
    }

    @Test
    void adminAdjustPointsDecreaseFailsWhenShort() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setPoints(5);
        when(extMapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(extMapper.adjustPoints(1L, -6)).thenReturn(0);
        CommonException ex = assertThrows(CommonException.class,
                () -> service.adminAdjustPoints(1L, -6, "x", null));
        assertTrue(ex.getMessage().contains("积分不足"));
    }

    @Test
    void adminAdjustPointsIncreaseWritesPayMethod() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setTenantId("-1");
        ext.setPoints(1);
        when(extMapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(extMapper.adjustPoints(1L, 2)).thenReturn(1);
        service.adminAdjustPoints(1L, 2, "代充", "WECHAT");
        verify(pointsLogService).appendLog(eq(1L), eq("-1"), eq("ADJUST"),
                eq(2), eq(3), any(), eq("代充"),
                isNull(), isNull(), isNull(), eq("WECHAT"));
    }

    @Test
    void adminAdjustRefundCreditDecreaseFailsWhenShort() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setRefundCredit(new BigDecimal("5.00"));
        when(extMapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(extMapper.debitRefundCredit(1L, new BigDecimal("6.00"))).thenReturn(0);
        CommonException ex = assertThrows(CommonException.class,
                () -> service.adminAdjustRefundCredit(1L, new BigDecimal("-6.00"), "x", null));
        assertTrue(ex.getMessage().contains("退款金不足"));
    }

    @Test
    void adminAdjustRefundCreditIncreaseWritesPayMethod() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setTenantId("-1");
        ext.setRefundCredit(new BigDecimal("1.00"));
        when(extMapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(extMapper.creditRefundCredit(1L, new BigDecimal("2.00"))).thenReturn(1);
        service.adminAdjustRefundCredit(1L, new BigDecimal("2.00"), "代充", "WECHAT");
        verify(refundFundLogService).appendLog(eq(1L), eq("-1"), any(), eq("ADJUST"),
                eq(new BigDecimal("2.00")), eq(new BigDecimal("3.00")), any(), eq("代充"),
                isNull(), isNull(), any(), eq("WECHAT"));
    }

    @Test
    void adminAdjustSubsidyDecreaseFailsWhenShort() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setSubsidyBalance(new BigDecimal("5.00"));
        when(extMapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(extMapper.debitSubsidyBalance(1L, new BigDecimal("6.00"))).thenReturn(0);
        CommonException ex = assertThrows(CommonException.class,
                () -> service.adminAdjustSubsidy(1L, new BigDecimal("-6.00"), "x", null));
        assertTrue(ex.getMessage().contains("补贴券不足"));
    }

    @Test
    void adminAdjustSubsidyIncreaseWritesPayMethod() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1L);
        ext.setTenantId("-1");
        ext.setSubsidyBalance(new BigDecimal("1.00"));
        when(extMapper.selectByIdForUpdate(1L)).thenReturn(ext);
        when(extMapper.creditSubsidyBalance(1L, new BigDecimal("2.00"))).thenReturn(1);
        service.adminAdjustSubsidy(1L, new BigDecimal("2.00"), "代充", "WECHAT");
        verify(subsidyLogService).appendLog(eq(1L), eq("-1"), any(), eq("ADJUST"),
                eq(new BigDecimal("2.00")), eq(new BigDecimal("3.00")), eq("管理员调整"), eq("代充"),
                isNull(), isNull(), isNull(), isNull(), isNull(), eq("WECHAT"));
    }
}
