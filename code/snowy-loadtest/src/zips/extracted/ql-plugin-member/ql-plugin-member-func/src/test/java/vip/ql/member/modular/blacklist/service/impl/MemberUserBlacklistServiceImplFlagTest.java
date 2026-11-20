package vip.ql.member.modular.blacklist.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.blacklist.entity.MemberUserBlacklist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

@ExtendWith(MockitoExtension.class)
class MemberUserBlacklistServiceImplFlagTest {

    private MemberUserBlacklistServiceImpl service;

    @BeforeEach
    void setUp() {
        service = spy(new MemberUserBlacklistServiceImpl());
    }

    @Test
    void flagsAllowWhenUserNotInBlacklist() {
        doReturn(null).when(service).getOne(any(), eq(false));

        assertTrue(service.canPay(1L));
        assertTrue(service.canPointsExchange(1L));
        assertTrue(service.canWithdraw(1L));
        assertTrue(service.canTransfer(1L));
        assertFalse(service.isDisabled(1L));
    }

    @Test
    void flagsFollowBlacklistRow() {
        MemberUserBlacklist row = new MemberUserBlacklist();
        row.setCanPay("N");
        row.setCanPointsExchange("Y");
        row.setCanWithdraw("N");
        row.setCanTransfer("N");
        row.setDisabled("Y");
        doReturn(row).when(service).getOne(any(), eq(false));

        assertFalse(service.canPay(1L));
        assertTrue(service.canPointsExchange(1L));
        assertFalse(service.canWithdraw(1L));
        assertFalse(service.canTransfer(1L));
        assertTrue(service.isDisabled(1L));
    }

    @Test
    void assertCanPayThrowsWhenForbidden() {
        MemberUserBlacklist row = new MemberUserBlacklist();
        row.setCanPay("N");
        doReturn(row).when(service).getOne(any(), eq(false));

        CommonException ex = assertThrows(CommonException.class, () -> service.assertCanPay(1L));
        assertEquals("当前账号无法支付", ex.getMessage());
    }

    @Test
    void assertCanWithdrawThrowsWhenForbidden() {
        MemberUserBlacklist row = new MemberUserBlacklist();
        row.setCanWithdraw("N");
        doReturn(row).when(service).getOne(any(), eq(false));

        CommonException ex = assertThrows(CommonException.class, () -> service.assertCanWithdraw(1L));
        assertEquals("当前账号无法提现", ex.getMessage());
    }

    @Test
    void assertCanTransferThrowsWhenForbidden() {
        MemberUserBlacklist row = new MemberUserBlacklist();
        row.setCanTransfer("N");
        doReturn(row).when(service).getOne(any(), eq(false));

        CommonException ex = assertThrows(CommonException.class, () -> service.assertCanTransfer(1L));
        assertEquals("当前账号无法转赠", ex.getMessage());
    }
}
