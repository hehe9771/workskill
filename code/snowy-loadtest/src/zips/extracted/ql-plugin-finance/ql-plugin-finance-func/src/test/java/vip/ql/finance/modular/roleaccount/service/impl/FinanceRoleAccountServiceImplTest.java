/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.mapper.FinanceRoleAccountMapper;
import vip.ql.finance.modular.roleaccount.mapper.FinanceRoleFlowMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 角色账户原子借贷与流水幂等单元测试
 */
@ExtendWith(MockitoExtension.class)
class FinanceRoleAccountServiceImplTest {

    @Mock
    private FinanceRoleAccountMapper financeRoleAccountMapper;

    @Mock
    private FinanceRoleFlowMapper financeRoleFlowMapper;

    @InjectMocks
    private FinanceRoleAccountServiceImpl financeRoleAccountService;

    @Test
    void debit_throwsWhenAtomicDebitReportsInsufficientBalance() {
        FinanceRoleAccount account = account(100L, 1L, "10.00");
        when(financeRoleAccountMapper.selectOne(any())).thenReturn(account);
        when(financeRoleAccountMapper.debitBalance(1L, new BigDecimal("20.00"))).thenReturn(0);

        assertThrows(CommonException.class, () ->
                financeRoleAccountService.debit(1L, new BigDecimal("20.00"),
                        "WITHDRAW", "CASH", null, null));

        verify(financeRoleFlowMapper, never()).insert(any());
    }

    @Test
    void creditIfAbsent_reservesBusinessKeyBeforeAtomicCredit() {
        FinanceRoleAccount beforeAccount = account(100L, 1L, "10.00");
        FinanceRoleAccount afterAccount = account(100L, 1L, "15.00");
        when(financeRoleAccountMapper.selectOne(any())).thenReturn(beforeAccount, afterAccount);
        when(financeRoleAccountMapper.creditBalance(1L, new BigDecimal("5.00"))).thenReturn(1);
        when(financeRoleFlowMapper.updateById(any())).thenReturn(1);

        boolean credited = financeRoleAccountService.creditIfAbsent(1L, new BigDecimal("5.00"),
                "SETTLE", "ORDER_ALLOC", "detail-1", "入账");

        assertTrue(credited);
        ArgumentCaptor<FinanceRoleFlow> flowCaptor = ArgumentCaptor.forClass(FinanceRoleFlow.class);
        verify(financeRoleFlowMapper).updateById(flowCaptor.capture());
        assertEquals(0, flowCaptor.getValue().getBeforeBalance().compareTo(new BigDecimal("10.00")));
        assertEquals(0, flowCaptor.getValue().getAfterBalance().compareTo(new BigDecimal("15.00")));
    }

    @Test
    void creditIfAbsent_returnsFalseWhenSameBusinessFlowAlreadyExists() {
        FinanceRoleAccount account = account(100L, 1L, "10.00");
        FinanceRoleFlow existing = new FinanceRoleFlow();
        existing.setAccountId(100L);
        existing.setScene("SETTLE");
        existing.setAmount(new BigDecimal("5.00"));
        when(financeRoleAccountMapper.selectOne(any())).thenReturn(account);
        when(financeRoleFlowMapper.insert(any())).thenThrow(new DuplicateKeyException("duplicate"));
        when(financeRoleFlowMapper.selectByBusinessKeyForUpdate("ORDER_ALLOC", "detail-1"))
                .thenReturn(existing);

        boolean credited = financeRoleAccountService.creditIfAbsent(1L, new BigDecimal("5.00"),
                "SETTLE", "ORDER_ALLOC", "detail-1", "重复回调");

        assertFalse(credited);
        verify(financeRoleAccountMapper, never()).creditBalance(any(), any());
    }

    @Test
    void existsFlow_returnsFalseWhenBizBlank() {
        assertFalse(financeRoleAccountService.existsFlow(null, "x"));
        assertFalse(financeRoleAccountService.existsFlow("ORDER_ALLOC", ""));
    }

    private FinanceRoleAccount account(Long id, Long roleId, String balance) {
        FinanceRoleAccount account = new FinanceRoleAccount();
        account.setId(id);
        account.setRoleId(roleId);
        account.setUserId(1L);
        account.setBalance(new BigDecimal(balance));
        account.setTenantId("-1");
        return account;
    }
}
