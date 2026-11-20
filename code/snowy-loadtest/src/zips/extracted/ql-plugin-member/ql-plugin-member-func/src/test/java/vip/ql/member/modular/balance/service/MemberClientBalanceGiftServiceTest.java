package vip.ql.member.modular.balance.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberClientBalanceGiftServiceTest {

    @Mock
    private MemberClientGiftGuard memberClientGiftGuard;
    @Mock
    private MemberTransferRelationService memberTransferRelationService;
    @Mock
    private MemberBalanceAsyncTransferService memberBalanceAsyncTransferService;
    @Mock
    private vip.ql.member.modular.blacklist.service.MemberUserBlacklistService memberUserBlacklistService;

    private MemberClientBalanceGiftService service;

    @BeforeEach
    void setUp() {
        service = new MemberClientBalanceGiftService(
                memberClientGiftGuard, memberTransferRelationService, memberBalanceAsyncTransferService,
                memberUserBlacklistService);
    }

    @Test
    void submitPersonalRejectsWhenBlacklistForbidsTransfer() {
        doThrow(new CommonException("当前账号无法转赠"))
                .when(memberUserBlacklistService).assertCanTransfer(1L);

        CommonException ex = assertThrows(CommonException.class, () -> service.submitPersonal(1L, param()));
        assertEquals("当前账号无法转赠", ex.getMessage());
        verify(memberBalanceAsyncTransferService, never()).submitMemberWallet(any());
    }

    @Test
    void submitPersonalRejectsWhenGuardFails() {
        doThrow(new CommonException("余额转赠未开启"))
                .when(memberClientGiftGuard).assertAllowed(1L, null);

        CommonException ex = assertThrows(CommonException.class, () -> service.submitPersonal(1L, param()));
        assertEquals("余额转赠未开启", ex.getMessage());
        verify(memberBalanceAsyncTransferService, never()).submitMemberWallet(any());
    }

    @Test
    void submitPersonalRejectsWhenRelationFails() {
        doThrow(new CommonException("仅可向团队下级或直线上级转账"))
                .when(memberTransferRelationService).resolveAllowedRelation(1L, 2L);

        CommonException ex = assertThrows(CommonException.class, () -> service.submitPersonal(1L, param()));
        assertEquals("仅可向团队下级或直线上级转账", ex.getMessage());
        verify(memberBalanceAsyncTransferService, never()).submitMemberWallet(any());
    }

    @Test
    void submitPersonalCallsAsyncWalletWhenAllowed() {
        MemberBalanceTransfer pending = new MemberBalanceTransfer();
        pending.setStatus("PENDING");
        when(memberBalanceAsyncTransferService.submitMemberWallet(any())).thenReturn(pending);

        MemberBalanceTransfer result = service.submitPersonal(1L, param());

        assertSame(pending, result);
        verify(memberUserBlacklistService).assertCanTransfer(1L);
        verify(memberClientGiftGuard).assertAllowed(1L, null);
        verify(memberTransferRelationService).resolveAllowedRelation(1L, 2L);
        verify(memberBalanceAsyncTransferService).submitMemberWallet(any(MemberBalanceTransferParam.class));
    }

    private static MemberBalanceTransferParam param() {
        MemberBalanceTransferParam param = new MemberBalanceTransferParam();
        param.setClientRequestId("req-1");
        param.setToUserId(2L);
        param.setAmount(new BigDecimal("10.00"));
        return param;
    }
}
