package vip.ql.finance.modular.currency.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;
import vip.ql.finance.modular.currency.mapper.FinanceUserCurrencyAccountMapper;
import vip.ql.finance.modular.currency.param.FinanceCommissionConvertParam;
import vip.ql.finance.modular.currency.result.FinanceCommissionConvertResult;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyTradeFlowService;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceCommissionConvertRetryTest {

    private FinanceUserCurrencyAccountMapper mapper;
    private MemberWalletApi memberWalletApi;
    private FinanceCurrencyAccountServiceImpl service;
    private FinanceTransferFeeRulesResult feeRules;

    @BeforeEach
    void setUp() {
        mapper = mock(FinanceUserCurrencyAccountMapper.class);
        memberWalletApi = mock(MemberWalletApi.class);
        FinanceCurrencyConfigService configService = mock(FinanceCurrencyConfigService.class);
        FinanceCurrencyConfig config = new FinanceCurrencyConfig();
        config.setStatus("ENABLE");
        config.setAllowOverdraft("N");
        when(configService.queryByCode("COMMISSION")).thenReturn(config);
        FinanceRuleConfigService rules = mock(FinanceRuleConfigService.class);
        feeRules = new FinanceTransferFeeRulesResult();
        feeRules.setCommissionToBalanceEnabled(true);
        when(rules.getTransferFeeRules()).thenReturn(feeRules);
        @SuppressWarnings("unchecked")
        FinanceCurrencyTradeFlowService flowService = mock(FinanceCurrencyTradeFlowService.class);
        @SuppressWarnings("unchecked")
        LambdaQueryChainWrapper<FinanceCurrencyTradeFlow> chain = mock(LambdaQueryChainWrapper.class);
        when(flowService.lambdaQuery()).thenReturn(chain);
        when(chain.eq(any(), any())).thenReturn(chain);
        when(chain.count()).thenReturn(1L);
        FinanceUserCurrencyAccount account = new FinanceUserCurrencyAccount();
        account.setId(9L);
        account.setUserId(1L);
        account.setStatus("NORMAL");
        account.setBalance(new BigDecimal("80.00"));
        when(mapper.selectForUpdate(1L, "COMMISSION")).thenReturn(account);

        service = new FinanceCurrencyAccountServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "financeCurrencyConfigService", configService);
        ReflectionTestUtils.setField(service, "financeCurrencyTradeFlowService", flowService);
        ReflectionTestUtils.setField(service, "financeRuleConfigService", rules);
        ReflectionTestUtils.setField(service, "memberWalletApi", memberWalletApi);
    }

    @Test
    void existingCommissionFlowStillCreditsTheWallet() {
        FinanceCommissionConvertParam param = new FinanceCommissionConvertParam();
        param.setTarget("BALANCE");
        param.setAmount(new BigDecimal("20.00"));
        param.setClientRequestId("convert-1");

        service.convertCommission(1L, param);

        verify(mapper, never()).changeBalance(any(), any(), any(Boolean.class));
        verify(memberWalletApi).creditBalancePlain(any(MemberWalletChangeParam.class));
    }

    @Test
    void balanceAndSubsidyCreditTheAmountAfterTheirOwnFees() {
        FinanceTransferFeeItemResult balanceFee = new FinanceTransferFeeItemResult();
        balanceFee.setMode("RATE");
        balanceFee.setRatePercent(new BigDecimal("10"));
        feeRules.setCommissionToBalance(balanceFee);
        FinanceTransferFeeItemResult subsidyFee = new FinanceTransferFeeItemResult();
        subsidyFee.setMode("FIXED");
        subsidyFee.setFixedAmount(new BigDecimal("1.50"));
        feeRules.setCommissionToSubsidy(subsidyFee);
        feeRules.setCommissionToSubsidyEnabled(true);

        FinanceCommissionConvertParam balanceParam = new FinanceCommissionConvertParam();
        balanceParam.setTarget("BALANCE");
        balanceParam.setAmount(new BigDecimal("20.00"));
        balanceParam.setClientRequestId("convert-balance");
        FinanceCommissionConvertResult balanceResult = service.convertCommission(1L, balanceParam);

        FinanceCommissionConvertParam subsidyParam = new FinanceCommissionConvertParam();
        subsidyParam.setTarget("SUBSIDY");
        subsidyParam.setAmount(new BigDecimal("20.00"));
        subsidyParam.setClientRequestId("convert-subsidy");
        FinanceCommissionConvertResult subsidyResult = service.convertCommission(1L, subsidyParam);

        assertEquals(0, new BigDecimal("2.00").compareTo(balanceResult.getFee()));
        assertEquals(0, new BigDecimal("18.00").compareTo(balanceResult.getArriveAmount()));
        assertEquals(0, new BigDecimal("1.50").compareTo(subsidyResult.getFee()));
        assertEquals(0, new BigDecimal("18.50").compareTo(subsidyResult.getArriveAmount()));

        ArgumentCaptor<MemberWalletChangeParam> balanceCredit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).creditBalancePlain(balanceCredit.capture());
        assertEquals(0, new BigDecimal("18.00").compareTo(balanceCredit.getValue().getAmount()));

        ArgumentCaptor<MemberWalletChangeParam> subsidyCredit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).creditSubsidy(subsidyCredit.capture());
        assertEquals(0, new BigDecimal("18.50").compareTo(subsidyCredit.getValue().getAmount()));
    }
}
