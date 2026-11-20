package vip.ql.member.modular.balance.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.member.modular.balance.service.impl.MemberClientGiftGuardImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberClientGiftGuardTest {

    @Mock
    private FinanceMemberSupportApi financeMemberSupportApi;

    private MemberClientGiftGuardImpl guard;

    @BeforeEach
    void setUp() {
        guard = new MemberClientGiftGuardImpl(financeMemberSupportApi);
    }

    @Test
    void rejectsWhenGiftDisabled() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules(false, List.of("USER")));

        CommonException ex = assertThrows(CommonException.class, () -> guard.assertAllowed(1L, null));
        assertEquals("余额转赠未开启", ex.getMessage());
    }

    @Test
    void rejectsPersonalWhenUserNotInAllowlist() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules(true, List.of("providerB")));

        CommonException ex = assertThrows(CommonException.class, () -> guard.assertAllowed(1L, null));
        assertEquals("当前身份不允许转赠", ex.getMessage());
    }

    @Test
    void rejectsWhenAllowlistEmpty() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules(true, List.of()));

        CommonException ex = assertThrows(CommonException.class, () -> guard.assertAllowed(1L, null));
        assertEquals("当前身份不允许转赠", ex.getMessage());
    }

    @Test
    void allowsPersonalWhenUserInAllowlist() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules(true, List.of("USER")));

        assertDoesNotThrow(() -> guard.assertAllowed(1L, null));
    }

    @Test
    void allowsRoleWhenBeneficiaryInAllowlist() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules(true, List.of("providerB")));
        BizRole role = new BizRole();
        role.setBeneficiaryCode("providerB");
        when(financeMemberSupportApi.requireOwnedActiveRole(1L, 9001L)).thenReturn(role);

        assertDoesNotThrow(() -> guard.assertAllowed(1L, 9001L));
    }

    @Test
    void rejectsRoleWhenOnlyUserAllowed() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules(true, List.of("USER")));
        BizRole role = new BizRole();
        role.setBeneficiaryCode("providerB");
        when(financeMemberSupportApi.requireOwnedActiveRole(1L, 9001L)).thenReturn(role);

        CommonException ex = assertThrows(CommonException.class, () -> guard.assertAllowed(1L, 9001L));
        assertEquals("当前身份不允许转赠", ex.getMessage());
    }

    @Test
    void giftConfigExposesBalanceWithdrawSwitch() {
        FinanceTransferFeeRulesResult closed = rules(false, List.of());
        closed.setBalanceWithdrawEnabled(false);
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(closed);
        assertFalse(guard.giftConfig().getBalanceWithdrawEnabled());

        FinanceTransferFeeRulesResult opened = rules(false, List.of());
        opened.setBalanceWithdrawEnabled(true);
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(opened);
        assertTrue(guard.giftConfig().getBalanceWithdrawEnabled());
    }

    private static FinanceTransferFeeRulesResult rules(boolean enabled, List<String> codes) {
        FinanceTransferFeeRulesResult result = new FinanceTransferFeeRulesResult();
        result.setGiftEnabled(enabled);
        result.setGiftRoleCodes(codes);
        return result;
    }
}
