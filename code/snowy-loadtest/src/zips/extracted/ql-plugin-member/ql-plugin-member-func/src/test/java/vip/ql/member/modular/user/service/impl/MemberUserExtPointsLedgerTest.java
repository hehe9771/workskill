package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.points.service.MemberPointsLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberPointsSceneEnum;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberUserExtPointsLedgerTest {

    private MemberUserExtMapper mapper;
    private MemberPointsLogService pointsLogService;
    private MemberUserExtServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(MemberUserExtMapper.class);
        pointsLogService = mock(MemberPointsLogService.class);
        service = new MemberUserExtServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "memberBalanceLogService", mock(MemberBalanceLogService.class));
        ReflectionTestUtils.setField(service, "memberPointsLogService", pointsLogService);
        MemberUserExt ext = new MemberUserExt();
        ext.setId(1001L);
        ext.setTenantId("tenant-1");
        ext.setPoints(100);
        when(mapper.selectById(1001L)).thenReturn(ext);
        when(mapper.selectByIdForUpdate(1001L)).thenReturn(ext);
    }

    @Test
    void creditPointsIsIdempotentByBizId() {
        when(pointsLogService.existsBySceneAndBizId(MemberPointsSceneEnum.ORDER_GIFT.getValue(), "order-1"))
                .thenReturn(false, true);
        when(mapper.adjustPoints(1001L, 50)).thenReturn(1);

        service.creditPoints(1001L, 50, MemberPointsSceneEnum.ORDER_GIFT.getValue(),
                1622376431L, "NO-1", "order-1", "收货赠分");
        service.creditPoints(1001L, 50, MemberPointsSceneEnum.ORDER_GIFT.getValue(),
                1622376431L, "NO-1", "order-1", "收货赠分");

        verify(mapper, times(1)).adjustPoints(1001L, 50);
        verify(pointsLogService, times(1)).appendLog(eq(1001L), eq("tenant-1"),
                eq(MemberPointsSceneEnum.ORDER_GIFT.getValue()), eq(50), eq(150),
                eq(MemberPointsSceneEnum.ORDER_GIFT.getLabel()), eq("收货赠分"),
                eq(1622376431L), eq("NO-1"), eq("order-1"), isNull());
    }

    @Test
    void debitPointsStrictFailsWhenInsufficient() {
        when(pointsLogService.existsBySceneAndBizId(anyString(), anyString())).thenReturn(false);

        assertThrows(CommonException.class, () ->
                service.debitPoints(1001L, 200, MemberPointsSceneEnum.EXCHANGE.getValue(),
                        2042244693L, "NO-2", "order-2", "兑换", true));

        verify(mapper, never()).adjustPoints(org.mockito.ArgumentMatchers.<Long>any(), anyInt());
    }

    @Test
    void debitPointsNonStrictClawsBackToZero() {
        when(pointsLogService.existsBySceneAndBizId(anyString(), anyString())).thenReturn(false);
        when(mapper.adjustPoints(1001L, -100)).thenReturn(1);

        int actual = service.debitPoints(1001L, 200, MemberPointsSceneEnum.REFUND.getValue(),
                247275203L, "NO-3", "refund-1", "退款扣回", false);

        assertEquals(100, actual);
        verify(mapper).adjustPoints(1001L, -100);
        verify(pointsLogService).appendLog(eq(1001L), eq("tenant-1"),
                eq(MemberPointsSceneEnum.REFUND.getValue()), eq(-100), eq(0),
                eq(MemberPointsSceneEnum.REFUND.getLabel()),
                eq("退款扣回（应扣200，实扣100）"),
                eq(247275203L), eq("NO-3"), eq("refund-1"), isNull());
    }
}
