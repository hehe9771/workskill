/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.bankcard.entity.FinanceUserBankCard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FinanceUserBankCardRulesTest {

    @Test
    void normalizeStripsSpacesAndRejectsShortNumbers() {
        assertEquals("6222000012345678", FinanceUserBankCardRules.normalizeCardNo("6222 0000 1234 5678"));
        assertThrows(CommonException.class, () -> FinanceUserBankCardRules.normalizeCardNo("12345"));
    }

    @Test
    void otherUserCannotReuseBoundOrUnboundCard() {
        FinanceUserBankCard bound = card(1L, FinanceUserBankCardRules.BOUND);
        FinanceUserBankCard unbound = card(1L, FinanceUserBankCardRules.UNBOUND);
        assertThrows(CommonException.class, () -> FinanceUserBankCardRules.prepareResubmit(bound, 2L));
        assertThrows(CommonException.class, () -> FinanceUserBankCardRules.prepareResubmit(unbound, 2L));
    }

    @Test
    void ownerCanResubmitUnboundCardAndCannotDuplicateBoundCard() {
        FinanceUserBankCard unbound = card(1L, FinanceUserBankCardRules.UNBOUND);
        assertSame(unbound, FinanceUserBankCardRules.prepareResubmit(unbound, 1L));
        FinanceUserBankCard bound = card(1L, FinanceUserBankCardRules.BOUND);
        assertThrows(CommonException.class, () -> FinanceUserBankCardRules.prepareResubmit(bound, 1L));
        assertNull(FinanceUserBankCardRules.prepareResubmit(null, 1L));
    }

    @Test
    void pendingCardCannotBeSubmittedAgain() {
        FinanceUserBankCard pending = card(1L, FinanceUserBankCardRules.BIND_PENDING);
        assertThrows(CommonException.class, () -> FinanceUserBankCardRules.prepareResubmit(pending, 1L));
    }

    private FinanceUserBankCard card(Long userId, String status) {
        FinanceUserBankCard card = new FinanceUserBankCard();
        card.setUserId(userId);
        card.setStatus(status);
        return card;
    }
}
