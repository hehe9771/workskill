package vip.ql.finance.modular.currency.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;
import vip.ql.finance.modular.currency.mapper.FinanceUserCurrencyAccountMapper;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyTradeFlowService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceCurrencyAccountRestoreTest {

    private FinanceUserCurrencyAccountMapper mapper;
    private FinanceCurrencyTradeFlowService flowService;
    private FinanceCurrencyConfigService configService;
    private FinanceCurrencyAccountServiceImpl service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        mapper = mock(FinanceUserCurrencyAccountMapper.class);
        flowService = mock(FinanceCurrencyTradeFlowService.class);
        configService = mock(FinanceCurrencyConfigService.class);

        LambdaQueryChainWrapper<FinanceCurrencyTradeFlow> flowQuery = mock(LambdaQueryChainWrapper.class);
        when(flowService.lambdaQuery()).thenReturn(flowQuery);
        when(flowQuery.eq(any(), any())).thenReturn(flowQuery);
        when(flowQuery.count()).thenReturn(0L);

        FinanceUserCurrencyAccount account = new FinanceUserCurrencyAccount();
        account.setId(1L);
        account.setUserId(1L);
        account.setCurrencyCode("POINTS");
        account.setStatus("NORMAL");
        account.setBalance(new BigDecimal("50.00"));
        when(mapper.selectList(any())).thenReturn(List.of(account));
        when(mapper.selectForUpdate(1L, "POINTS")).thenReturn(account);

        service = new FinanceCurrencyAccountServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "financeCurrencyConfigService", configService);
        ReflectionTestUtils.setField(service, "financeCurrencyTradeFlowService", flowService);
    }

    @Test
    void restoreCreditsWhenConfigDisabled() {
        FinanceCurrencyConfig config = disabledConfig();
        when(configService.queryByCode("POINTS")).thenReturn(config);
        when(mapper.changeBalance(1L, new BigDecimal("10.00"), false)).thenReturn(1);

        service.restoreForOrder(1L, "POINTS", new BigDecimal("10.00"), 1L, "订单取消回补");

        verify(mapper).changeBalance(1L, new BigDecimal("10.00"), false);
        verify(flowService).appendFlow(1L, "POINTS", new BigDecimal("10.00"),
                new BigDecimal("60.00"), "ORDER_RESTORE", "1", "订单取消回补");
    }

    @Test
    void deductStillRejectsDisabledConfig() {
        when(configService.queryByCode("POINTS")).thenReturn(disabledConfig());

        assertThrows(CommonException.class, () ->
                service.deductForOrder(1L, "POINTS", new BigDecimal("10.00"), 1L, "扣减"));

        verify(mapper, never()).changeBalance(any(), any(), any(Boolean.class));
    }

    private static FinanceCurrencyConfig disabledConfig() {
        FinanceCurrencyConfig config = new FinanceCurrencyConfig();
        config.setStatus("DISABLE");
        config.setAllowOverdraft("N");
        return config;
    }
}
