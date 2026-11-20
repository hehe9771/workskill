package vip.ql.finance.modular.currency.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.currency.mapper.FinanceUserCurrencyAccountMapper;
import vip.ql.finance.modular.currency.param.FinanceCommissionConvertParam;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 盟主、服务商按全部佣金转出。普通用户只扣签到进入佣金的补贴金。
 */
class FinanceCommissionConvertPoolTest {

    private static final Long USER_ID = 1L;

    private FinanceRoleAccountService financeRoleAccountService;
    private FinanceRoleResolveService financeRoleResolveService;
    private BizRoleMapper bizRoleMapper;
    private MemberWalletApi memberWalletApi;
    private FinanceCurrencyAccountServiceImpl service;

    @BeforeEach
    void setUp() {
        financeRoleAccountService = mock(FinanceRoleAccountService.class);
        financeRoleResolveService = mock(FinanceRoleResolveService.class);
        bizRoleMapper = mock(BizRoleMapper.class);
        memberWalletApi = mock(MemberWalletApi.class);
        FinanceRuleConfigService rules = mock(FinanceRuleConfigService.class);
        FinanceTransferFeeRulesResult feeRules = new FinanceTransferFeeRulesResult();
        feeRules.setCommissionToBalanceRoleCodes(List.of("USER", "providerB", "custom_stationmaster", "deliveryStation"));
        when(rules.getTransferFeeRules()).thenReturn(feeRules);
        when(financeRoleAccountService.existsFlow(anyString(), anyString())).thenReturn(false);
        when(bizRoleMapper.selectList(org.mockito.ArgumentMatchers.<Wrapper<BizRole>>any())).thenReturn(List.of());
        FinanceUserCurrencyAccountMapper mapper = mock(FinanceUserCurrencyAccountMapper.class);

        service = new FinanceCurrencyAccountServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "financeRuleConfigService", rules);
        ReflectionTestUtils.setField(service, "financeRoleAccountService", financeRoleAccountService);
        ReflectionTestUtils.setField(service, "financeRoleResolveService", financeRoleResolveService);
        ReflectionTestUtils.setField(service, "bizRoleMapper", bizRoleMapper);
        ReflectionTestUtils.setField(service, "memberWalletApi", memberWalletApi);
    }

    @Test
    void servicerConvertsWholeCommissionBalance() {
        stubRole(10L, "providerB", "providerb");
        when(financeRoleAccountService.getByRoleId(10L)).thenReturn(gold(10L, "12.00", "400.00"));

        service.convertCommission(USER_ID, param("providerB", "400"));

        verify(financeRoleAccountService).debit(eq(10L), eq(new BigDecimal("400.00")),
                anyString(), anyString(), anyString(), anyString());
        verify(financeRoleAccountService, never()).convertSubsidyGold(anyLong(), any(BigDecimal.class),
                anyString(), anyString(), anyString(), anyString());
        ArgumentCaptor<MemberWalletChangeParam> captor = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).creditBalancePlain(captor.capture());
        assertEquals(new BigDecimal("400.00"), captor.getValue().getAmount());
    }

    @Test
    void servicerShortfallDoesNotUseSubsidyGoldAlone() {
        stubRole(10L, "providerB", "providerb");
        when(financeRoleAccountService.getByRoleId(10L)).thenReturn(gold(10L, "500.00", "1.00"));

        CommonException ex = assertThrows(CommonException.class,
                () -> service.convertCommission(USER_ID, param("providerB", "20")));

        assertEquals("角色账户余额不足，当前余额为：1.00", ex.getMessage());
        verify(financeRoleAccountService, never()).debit(anyLong(), any(BigDecimal.class),
                anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void ordinaryUserConvertsSignInGoldOnly() {
        when(financeRoleAccountService.list(org.mockito.ArgumentMatchers.<Wrapper<FinanceRoleAccount>>any()))
                .thenReturn(List.of(gold(10L, "12.00", "400.00")));

        service.convertCommission(USER_ID, param("USER", "12"));

        verify(financeRoleAccountService).convertSubsidyGold(eq(10L), eq(new BigDecimal("12.00")),
                anyString(), anyString(), anyString(), anyString());
        verify(financeRoleAccountService, never()).debit(anyLong(), any(BigDecimal.class),
                anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void ordinaryUserCannotCoverSignInGoldWithOtherCommission() {
        when(financeRoleAccountService.list(org.mockito.ArgumentMatchers.<Wrapper<FinanceRoleAccount>>any()))
                .thenReturn(List.of(gold(10L, "1.00", "500.00")));

        CommonException ex = assertThrows(CommonException.class,
                () -> service.convertCommission(USER_ID, param("USER", "20")));

        assertEquals("补贴金余额不足，当前余额为：1.00", ex.getMessage());
    }

    @Test
    void sumsSignInGoldAcrossRoleAccountsForOrdinaryUser() {
        when(financeRoleAccountService.list(org.mockito.ArgumentMatchers.<Wrapper<FinanceRoleAccount>>any()))
                .thenReturn(List.of(gold(10L, "10.00", "0"), gold(11L, "15.00", "80.00")));

        service.convertCommission(USER_ID, param("USER", "20"));

        verify(financeRoleAccountService).convertSubsidyGold(eq(10L), eq(new BigDecimal("10.00")),
                anyString(), anyString(), eq("convert-1"), anyString());
        verify(financeRoleAccountService).convertSubsidyGold(eq(11L), eq(new BigDecimal("10.00")),
                anyString(), anyString(), eq("convert-1:11"), anyString());
        verify(financeRoleAccountService, never()).debit(anyLong(), any(BigDecimal.class),
                anyString(), anyString(), anyString(), anyString());
    }

    private void stubRole(Long roleId, String beneficiaryCode, String requestCode) {
        when(financeRoleResolveService.resolveRoleId(USER_ID, requestCode)).thenReturn(roleId);
        BizRole role = new BizRole();
        role.setId(roleId);
        role.setUserId(USER_ID);
        role.setBeneficiaryCode(beneficiaryCode);
        role.setStatus("active");
        when(financeRoleResolveService.requireOwnedActiveRole(USER_ID, roleId)).thenReturn(role);
    }

    private FinanceCommissionConvertParam param(String roleCode, String amount) {
        FinanceCommissionConvertParam param = new FinanceCommissionConvertParam();
        param.setTarget("BALANCE");
        param.setAmount(new BigDecimal(amount));
        param.setClientRequestId("convert-1");
        param.setRoleCode(roleCode);
        return param;
    }

    private FinanceRoleAccount gold(Long roleId, String subsidyGold, String balance) {
        FinanceRoleAccount account = new FinanceRoleAccount();
        account.setRoleId(roleId);
        account.setSubsidyGold(new BigDecimal(subsidyGold));
        account.setBalance(new BigDecimal(balance));
        return account;
    }
}
