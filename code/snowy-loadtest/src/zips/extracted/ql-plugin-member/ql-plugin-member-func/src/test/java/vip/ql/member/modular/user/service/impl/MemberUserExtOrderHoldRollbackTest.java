package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 真实的 freeze / unfreeze / rollback 方法，配会按 order_id + scene 记账、作废的流水假体。
 * 订单事务回滚后撤销冻结，同一订单再 preparePay 时必须再真的冻结一次。
 */
class MemberUserExtOrderHoldRollbackTest {

    private static final Long USER_ID = 1001L;
    private static final Long ORDER_ID = 1015L;
    private static final BigDecimal QTY = new BigDecimal("500");

    private MemberUserExtMapper mapper;
    private MemberUserExtServiceImpl service;
    private FakeLog voucherLog;
    private FakeLog subsidyLog;

    @BeforeEach
    void setUp() {
        mapper = mock(MemberUserExtMapper.class);
        MemberUserExt ext = new MemberUserExt();
        ext.setId(USER_ID);
        ext.setTenantId("-1");
        ext.setVoucherBalance(new BigDecimal("1000"));
        ext.setSubsidyBalance(new BigDecimal("100"));
        when(mapper.selectById(USER_ID)).thenReturn(ext);
        when(mapper.selectByIdForUpdate(USER_ID)).thenReturn(ext);
        when(mapper.freezeVoucherBalance(eq(USER_ID), any())).thenReturn(1);
        when(mapper.unfreezeVoucherBalance(eq(USER_ID), any())).thenReturn(1);
        when(mapper.freezeSubsidyBalance(eq(USER_ID), any())).thenReturn(1);
        when(mapper.unfreezeSubsidyBalance(eq(USER_ID), any())).thenReturn(1);

        voucherLog = new FakeLog();
        subsidyLog = new FakeLog();
        MemberVoucherLogService voucherService = mock(MemberVoucherLogService.class);
        when(voucherService.existsSceneForOrder(any(), anyString()))
                .thenAnswer(i -> voucherLog.exists(i.getArgument(0), i.getArgument(1)));
        when(voucherService.voidSceneForOrder(any(), anyString()))
                .thenAnswer(i -> voucherLog.voidScene(i.getArgument(0), i.getArgument(1)));
        org.mockito.Mockito.doAnswer(i -> {
            voucherLog.append(i.getArgument(8), i.getArgument(3));
            return null;
        }).when(voucherService).appendLog(any(), any(), any(), anyString(), any(), any(), any(), any(), any(),
                any(), any(), any(), any());
        MemberSubsidyLogService subsidyService = mock(MemberSubsidyLogService.class);
        when(subsidyService.existsSceneForOrder(any(), anyString()))
                .thenAnswer(i -> subsidyLog.exists(i.getArgument(0), i.getArgument(1)));
        when(subsidyService.voidSceneForOrder(any(), anyString()))
                .thenAnswer(i -> subsidyLog.voidScene(i.getArgument(0), i.getArgument(1)));
        org.mockito.Mockito.doAnswer(i -> {
            subsidyLog.append(i.getArgument(8), i.getArgument(3));
            return null;
        }).when(subsidyService).appendLog(any(), any(), any(), anyString(), any(), any(), any(), any(), any(),
                any(), any(), any(), any());

        service = new MemberUserExtServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "memberVoucherLogService", voucherService);
        ReflectionTestUtils.setField(service, "memberSubsidyLogService", subsidyService);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", mock(MemberClientUserMapper.class));
    }

    /** 事故现场：回滚路径用取消的 unfreeze，ORDER_HOLD 和 ORDER_RELEASE 都留着，再 freeze 直接返回，钱包没冻。 */
    @Test
    void releasingWithUnfreezeLeavesTheNextFreezeAsNoOp() {
        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");
        service.unfreezeVoucher(USER_ID, QTY, "ORDER_RELEASE", ORDER_ID, "NO-1", "解冻");
        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");

        verify(mapper, times(1)).freezeVoucherBalance(USER_ID, QTY);
    }

    @Test
    void voucherFreezeAgainAfterRollbackReallyFreezes() {
        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");
        service.rollbackVoucherHold(USER_ID, QTY, ORDER_ID, "NO-1", "回滚");
        verify(mapper).unfreezeVoucherBalance(USER_ID, QTY);
        assertFalse(voucherLog.exists(ORDER_ID, "ORDER_HOLD"));
        assertFalse(voucherLog.exists(ORDER_ID, "ORDER_RELEASE"));

        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");

        verify(mapper, times(2)).freezeVoucherBalance(USER_ID, QTY);
        assertTrue(voucherLog.exists(ORDER_ID, "ORDER_HOLD"));
    }

    @Test
    void subsidyFreezeAgainAfterRollbackReallyFreezes() {
        BigDecimal amount = new BigDecimal("67.10");
        service.freezeSubsidy(USER_ID, amount, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");
        service.rollbackSubsidyHold(USER_ID, amount, ORDER_ID, "NO-1", "回滚");
        verify(mapper).unfreezeSubsidyBalance(USER_ID, amount);

        service.freezeSubsidy(USER_ID, amount, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");

        verify(mapper, times(2)).freezeSubsidyBalance(USER_ID, amount);
        assertTrue(subsidyLog.exists(ORDER_ID, "ORDER_HOLD"));
    }

    /** 第二次冻结之后取消订单：RELEASE 没被回滚占用，unfreeze 能正常解冻第二次的冻结。 */
    @Test
    void cancelAfterRetryStillUnfreezesTheSecondHold() {
        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");
        service.rollbackVoucherHold(USER_ID, QTY, ORDER_ID, "NO-1", "回滚");
        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");

        service.unfreezeVoucher(USER_ID, QTY, "ORDER_RELEASE", ORDER_ID, "NO-1", "取消解冻");

        // 一次来自回滚撤销，一次来自取消解冻第二次的冻结
        verify(mapper, times(2)).unfreezeVoucherBalance(USER_ID, QTY);
        assertTrue(voucherLog.exists(ORDER_ID, "ORDER_RELEASE"));
    }

    @Test
    void rollbackWithoutHoldDoesNothing() {
        service.rollbackVoucherHold(USER_ID, QTY, ORDER_ID, "NO-1", "回滚");
        service.rollbackSubsidyHold(USER_ID, QTY, ORDER_ID, "NO-1", "回滚");

        verify(mapper, never()).unfreezeVoucherBalance(any(), any());
        verify(mapper, never()).unfreezeSubsidyBalance(any(), any());
    }

    @Test
    void rollbackDoesNotTouchAHoldThatWasAlreadyReleasedOrPaid() {
        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");
        service.unfreezeVoucher(USER_ID, QTY, "ORDER_RELEASE", ORDER_ID, "NO-1", "取消解冻");
        service.rollbackVoucherHold(USER_ID, QTY, ORDER_ID, "NO-1", "回滚");
        verify(mapper, times(1)).unfreezeVoucherBalance(USER_ID, QTY);
        assertTrue(voucherLog.exists(ORDER_ID, "ORDER_HOLD"));

        Long paidOrder = 2020L;
        service.freezeSubsidy(USER_ID, QTY, "ORDER_HOLD", paidOrder, "NO-2", "冻结");
        subsidyLog.append(paidOrder, "ORDER_PAY");
        service.rollbackSubsidyHold(USER_ID, QTY, paidOrder, "NO-2", "回滚");
        verify(mapper, never()).unfreezeSubsidyBalance(any(), any());
        assertTrue(subsidyLog.exists(paidOrder, "ORDER_HOLD"));
    }

    @Test
    void rollbackLeavesOtherOrdersHoldsAlone() {
        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", ORDER_ID, "NO-1", "冻结");
        service.freezeVoucher(USER_ID, QTY, "ORDER_HOLD", 9999L, "NO-9", "冻结");

        service.rollbackVoucherHold(USER_ID, QTY, ORDER_ID, "NO-1", "回滚");

        assertFalse(voucherLog.exists(ORDER_ID, "ORDER_HOLD"));
        assertTrue(voucherLog.exists(9999L, "ORDER_HOLD"));
        assertEquals(1, voucherLog.count(9999L, "ORDER_HOLD"));
    }

    /** 按 order_id + scene 记未删除流水，和 existsSceneForOrder 的 delete_flag = NOT_DELETE 条件一致。 */
    private static final class FakeLog {
        private final List<Object[]> rows = new ArrayList<>();

        void append(Long orderId, String scene) {
            rows.add(new Object[] {orderId, scene, Boolean.FALSE});
        }

        boolean exists(Long orderId, String scene) {
            return count(orderId, scene) > 0;
        }

        int count(Long orderId, String scene) {
            int n = 0;
            for (Object[] row : rows) {
                if (row[0].equals(orderId) && row[1].equals(scene) && !(Boolean) row[2]) {
                    n++;
                }
            }
            return n;
        }

        int voidScene(Long orderId, String scene) {
            int n = 0;
            for (Object[] row : rows) {
                if (row[0].equals(orderId) && row[1].equals(scene) && !(Boolean) row[2]) {
                    row[2] = Boolean.TRUE;
                    n++;
                }
            }
            return n;
        }
    }
}
