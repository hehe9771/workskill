/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.subsidy.enums.MemberSubsidySceneEnum;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberSubsidyWalletTest {

    @Mock
    private MemberUserExtMapper mapper;
    @Mock
    private MemberSubsidyLogService logService;
    @Mock
    private MemberClientUserMapper clientUserMapper;

    private MemberUserExtServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MemberUserExtServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "memberSubsidyLogService", logService);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", clientUserMapper);
    }

    @Test
    void creditSubsidyPositiveWritesAfterBalanceFromSelectAfterCredit() {
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("5.00");
        MemberUserExt locked = ext(userId, "10.00");
        MemberUserExt afterCredit = ext(userId, "15.00");
        when(mapper.selectById(userId)).thenReturn(locked);
        when(mapper.selectByIdForUpdate(userId)).thenReturn(locked, afterCredit);
        when(mapper.creditSubsidyBalance(userId, amount)).thenReturn(1);
        MemberClientUser client = new MemberClientUser();
        client.setCid(7);
        when(clientUserMapper.selectById(userId)).thenReturn(client);

        service.creditSubsidy(userId, amount, 2001L, "ono",
                MemberSubsidySceneEnum.LOTTERY_GRANT.getValue(), 1L);

        verify(mapper).creditSubsidyBalance(userId, amount);
        ArgumentCaptor<BigDecimal> afterCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        verify(logService).appendLog(eq(userId), eq("-1"), eq(7), eq("LOTTERY_GRANT"),
                eq(amount), afterCaptor.capture(), eq("签到发放"), isNull(), eq(2001L), eq("ono"),
                isNull(), isNull(), eq(1L));
        assertEquals(0, new BigDecimal("15.00").compareTo(afterCaptor.getValue()));
    }

    @Test
    void creditSubsidyNonPositiveThrows() {
        assertThrows(CommonException.class,
                () -> service.creditSubsidy(1L, BigDecimal.ZERO, 2001L, "ono",
                        MemberSubsidySceneEnum.LOTTERY_GRANT.getValue()));
        assertThrows(CommonException.class,
                () -> service.creditSubsidy(1L, new BigDecimal("-1.00"), 2001L, "ono",
                        MemberSubsidySceneEnum.LOTTERY_GRANT.getValue()));
        verify(mapper, never()).creditSubsidyBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void creditSubsidyPostCreditReselectNullThrowsWithoutSynthesizedAfterBalance() {
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("5.00");
        MemberUserExt locked = ext(userId, "10.00");
        when(mapper.selectById(userId)).thenReturn(locked);
        when(mapper.selectByIdForUpdate(userId)).thenReturn(locked, (MemberUserExt) null);
        when(mapper.creditSubsidyBalance(userId, amount)).thenReturn(1);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.creditSubsidy(userId, amount, 2001L, "ono",
                        MemberSubsidySceneEnum.LOTTERY_GRANT.getValue(), 1L));
        assertTrue(ex.getMessage().contains("会员账户不存在"));
        verify(mapper).creditSubsidyBalance(userId, amount);
        verify(logService, never()).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any());
    }

    @Test
    void debitSubsidyInsufficientThrowsCommonException() {
        Long userId = 1L;
        MemberUserExt locked = ext(userId, "1.00");
        when(mapper.selectById(userId)).thenReturn(locked);
        when(mapper.selectByIdForUpdate(userId)).thenReturn(locked);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.debitSubsidy(userId, new BigDecimal("10.00"), 2001L, "ono",
                        MemberSubsidySceneEnum.ORDER_PAY.getValue(), null));
        assertTrue(ex.getMessage().contains("补贴券不足"));
        verify(mapper, never()).debitSubsidyBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void creditSubsidyLocksBeforeCheckingRefundIdIdempotency() {
        Long userId = 1L;
        MemberUserExt locked = ext(userId, "10.00");
        when(mapper.selectById(userId)).thenReturn(locked);
        when(mapper.selectByIdForUpdate(userId)).thenReturn(locked);
        when(logService.existsRefund(1L)).thenReturn(true);

        service.creditSubsidy(userId, new BigDecimal("25.00"), 2001L, "ono",
                MemberSubsidySceneEnum.ORDER_REFUND.getValue(), null, 1L);

        InOrder inOrder = inOrder(mapper, logService);
        inOrder.verify(mapper).selectByIdForUpdate(userId);
        inOrder.verify(logService).existsRefund(1L);
        verify(mapper, never()).creditSubsidyBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(logService, never()).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any());
    }

    @Test
    void creditSubsidySecondPartialOrderRefundStillCreditsWhenRefundIdDiffers() {
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("25.00");
        MemberUserExt locked = ext(userId, "10.00");
        MemberUserExt afterCredit = ext(userId, "35.00");
        when(mapper.selectById(userId)).thenReturn(locked);
        when(mapper.selectByIdForUpdate(userId)).thenReturn(locked, afterCredit);
        when(mapper.creditSubsidyBalance(userId, amount)).thenReturn(1);
        when(logService.existsRefund(2L)).thenReturn(false);
        org.mockito.Mockito.lenient().when(logService.existsSceneForOrder(2001L,
                MemberSubsidySceneEnum.ORDER_REFUND.getValue())).thenReturn(true);
        MemberClientUser client = new MemberClientUser();
        client.setCid(3);
        when(clientUserMapper.selectById(userId)).thenReturn(client);

        service.creditSubsidy(userId, amount, 2001L, "ono",
                MemberSubsidySceneEnum.ORDER_REFUND.getValue(), null, 2L);

        verify(mapper).creditSubsidyBalance(userId, amount);
        verify(logService).appendLog(eq(userId), eq("-1"), eq(3), eq("ORDER_REFUND"),
                eq(amount), eq(new BigDecimal("35.00")), eq("取消退款回补"), isNull(), eq(2001L),
                eq("ono"), isNull(), eq(2L), isNull());
        verify(logService, never()).existsSceneForOrder(any(), any());
    }

    @Test
    void creditSubsidyDuplicateRefundIdDoesNotDoubleCredit() {
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("25.00");
        MemberUserExt locked = ext(userId, "10.00");
        MemberUserExt afterCredit = ext(userId, "35.00");
        when(mapper.selectById(userId)).thenReturn(locked);
        when(mapper.selectByIdForUpdate(userId)).thenReturn(locked, afterCredit);
        when(mapper.creditSubsidyBalance(userId, amount)).thenReturn(1);
        when(mapper.debitSubsidyBalance(userId, amount)).thenReturn(1);
        when(logService.existsRefund(1L)).thenReturn(false);
        MemberClientUser client = new MemberClientUser();
        client.setCid(3);
        when(clientUserMapper.selectById(userId)).thenReturn(client);
        doThrow(new DuplicateKeyException("uk_msl_refund_id")).when(logService).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any());

        assertDoesNotThrow(() -> service.creditSubsidy(userId, amount, 2001L, "ono",
                MemberSubsidySceneEnum.ORDER_REFUND.getValue(), null, 1L));

        verify(mapper).creditSubsidyBalance(userId, amount);
        verify(mapper).debitSubsidyBalance(userId, amount);
        verify(logService).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), eq(1L), any());
    }

    @Test
    void creditSubsidyDuplicateKeyDebitZeroThrows() {
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("25.00");
        MemberUserExt locked = ext(userId, "10.00");
        MemberUserExt afterCredit = ext(userId, "35.00");
        when(mapper.selectById(userId)).thenReturn(locked);
        when(mapper.selectByIdForUpdate(userId)).thenReturn(locked, afterCredit);
        when(mapper.creditSubsidyBalance(userId, amount)).thenReturn(1);
        when(mapper.debitSubsidyBalance(userId, amount)).thenReturn(0);
        when(logService.existsRefund(1L)).thenReturn(false);
        MemberClientUser client = new MemberClientUser();
        client.setCid(3);
        when(clientUserMapper.selectById(userId)).thenReturn(client);
        doThrow(new DuplicateKeyException("uk_msl_refund_id")).when(logService).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any());

        CommonException ex = assertThrows(CommonException.class,
                () -> service.creditSubsidy(userId, amount, 2001L, "ono",
                        MemberSubsidySceneEnum.ORDER_REFUND.getValue(), null, 1L));
        assertTrue(ex.getMessage().contains("补贴券"));
        verify(mapper).debitSubsidyBalance(userId, amount);
    }

    @Test
    void creditSubsidySameBizIdDoesNotCreditAgain() {
        Long userId = 1L;
        MemberUserExt locked = ext(userId, "10.00");
        when(mapper.selectById(userId)).thenReturn(locked);
        when(mapper.selectByIdForUpdate(userId)).thenReturn(locked);
        when(logService.existsBiz(userId, "LOTTERY_GRANT", "signin:1:8:2")).thenReturn(true);

        service.creditSubsidy(userId, new BigDecimal("5.00"), 2001L, "ono",
                MemberSubsidySceneEnum.LOTTERY_GRANT.getValue(), 8L, null, "signin:1:8:2");

        verify(mapper, never()).creditSubsidyBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(logService, never()).appendLogWithBiz(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(),
                any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any());
    }

    private static MemberUserExt ext(Long userId, String subsidy) {
        MemberUserExt row = new MemberUserExt();
        row.setId(userId);
        row.setTenantId("-1");
        row.setSubsidyBalance(new BigDecimal(subsidy));
        return row;
    }
}
