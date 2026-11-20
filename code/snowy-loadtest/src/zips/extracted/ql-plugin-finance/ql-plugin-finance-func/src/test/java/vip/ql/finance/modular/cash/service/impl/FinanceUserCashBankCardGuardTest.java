package vip.ql.finance.modular.cash.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.bankcard.FinanceUserBankCardRules;
import vip.ql.finance.modular.bankcard.entity.FinanceUserBankCard;
import vip.ql.finance.modular.bankcard.mapper.FinanceUserBankCardMapper;
import vip.ql.finance.modular.payeechange.entity.FinancePayeeChange;
import vip.ql.finance.modular.payeechange.service.FinancePayeeChangeService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FinanceUserCashBankCardGuardTest {

    @Test
    void rejectsWhenMapperMissing() {
        FinanceUserCashServiceImpl service = new FinanceUserCashServiceImpl();
        CommonException ex = assertThrows(CommonException.class, () ->
                ReflectionTestUtils.invokeMethod(service, "assertBankCardUsable", 1L, "p1", "6222021234567890"));
        assertTrue(ex.getMessage().contains("银行卡"));
    }

    @Test
    void rejectsWhenCardNumberCannotBeNormalized() {
        FinanceUserCashServiceImpl service = new FinanceUserCashServiceImpl();
        ReflectionTestUtils.setField(service, "financeUserBankCardMapper", mock(FinanceUserBankCardMapper.class));
        CommonException ex = assertThrows(CommonException.class, () ->
                ReflectionTestUtils.invokeMethod(service, "assertBankCardUsable", 1L, "p1", "12"));
        assertTrue(ex.getMessage().contains("银行卡号"));
    }

    @Test
    void rejectsWhenNoApprovedCardExists() {
        FinanceUserCashServiceImpl service = new FinanceUserCashServiceImpl();
        FinanceUserBankCardMapper mapper = mock(FinanceUserBankCardMapper.class);
        when(mapper.selectOne(any(Wrapper.class))).thenReturn(null);
        ReflectionTestUtils.setField(service, "financeUserBankCardMapper", mapper);
        CommonException ex = assertThrows(CommonException.class, () ->
                ReflectionTestUtils.invokeMethod(service, "assertBankCardUsable", 1L, "p1", "6222021234567890123"));
        assertTrue(ex.getMessage().contains("未审核"));
    }

    @Test
    void rejectsWhenChangeAuditPending() {
        FinanceUserCashServiceImpl service = new FinanceUserCashServiceImpl();
        FinanceUserBankCardMapper mapper = mock(FinanceUserBankCardMapper.class);
        when(mapper.selectOne(any(Wrapper.class))).thenReturn(boundCard());
        ReflectionTestUtils.setField(service, "financeUserBankCardMapper", mapper);
        FinancePayeeChangeService payeeChangeService = mock(FinancePayeeChangeService.class);
        when(payeeChangeService.findPending(1L, "p1")).thenReturn(new FinancePayeeChange());
        ReflectionTestUtils.setField(service, "financePayeeChangeService", payeeChangeService);
        CommonException ex = assertThrows(CommonException.class, () ->
                ReflectionTestUtils.invokeMethod(service, "assertBankCardUsable", 1L, "p1", "6222021234567890123"));
        assertTrue(ex.getMessage().contains("变更审核中"));
    }

    @Test
    void passesWhenBoundCardHasNoPendingChange() {
        FinanceUserCashServiceImpl service = new FinanceUserCashServiceImpl();
        FinanceUserBankCardMapper mapper = mock(FinanceUserBankCardMapper.class);
        when(mapper.selectOne(any(Wrapper.class))).thenReturn(boundCard());
        ReflectionTestUtils.setField(service, "financeUserBankCardMapper", mapper);
        FinancePayeeChangeService payeeChangeService = mock(FinancePayeeChangeService.class);
        when(payeeChangeService.findPending(1L, "p1")).thenReturn(null);
        ReflectionTestUtils.setField(service, "financePayeeChangeService", payeeChangeService);
        ReflectionTestUtils.invokeMethod(service, "assertBankCardUsable", 1L, "p1", "6222021234567890123");
    }

    private FinanceUserBankCard boundCard() {
        FinanceUserBankCard card = new FinanceUserBankCard();
        card.setUserId(1L);
        card.setPayeeId("p1");
        card.setStatus(FinanceUserBankCardRules.BOUND);
        card.setCardNo("6222021234567890123");
        return card;
    }
}
