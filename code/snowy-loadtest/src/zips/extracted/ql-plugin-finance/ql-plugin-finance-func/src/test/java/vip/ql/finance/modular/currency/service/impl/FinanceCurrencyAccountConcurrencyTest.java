package vip.ql.finance.modular.currency.service.impl;

import org.apache.ibatis.annotations.Update;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;
import vip.ql.finance.modular.currency.mapper.FinanceUserCurrencyAccountMapper;
import vip.ql.finance.modular.currency.param.FinanceCurrencyAccountAdjustParam;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyTradeFlowService;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceCurrencyAccountConcurrencyTest {

    private FinanceUserCurrencyAccountMapper mapper;
    private FinanceCurrencyTradeFlowService flowService;
    private FinanceCurrencyAccountServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(FinanceUserCurrencyAccountMapper.class);
        flowService = mock(FinanceCurrencyTradeFlowService.class);
        FinanceCurrencyConfigService configService = mock(FinanceCurrencyConfigService.class);
        FinanceCurrencyConfig config = new FinanceCurrencyConfig();
        config.setStatus("ENABLE");
        config.setAllowOverdraft("N");
        when(configService.queryByCode("CNY")).thenReturn(config);

        FinanceUserCurrencyAccount account = new FinanceUserCurrencyAccount();
        account.setId(1L);
        account.setUserId(1L);
        account.setCurrencyCode("CNY");
        account.setStatus("NORMAL");
        account.setBalance(new BigDecimal("100.00"));
        when(mapper.selectList(any())).thenReturn(List.of(account));
        when(mapper.selectForUpdate(1L, "CNY")).thenReturn(account);

        service = new FinanceCurrencyAccountServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "financeCurrencyConfigService", configService);
        ReflectionTestUtils.setField(service, "financeCurrencyTradeFlowService", flowService);
    }

    @Test
    void adjustmentUsesLockedConditionalDatabaseIncrement() {
        when(mapper.changeBalance(1L, new BigDecimal("20.00"), false)).thenReturn(1);
        FinanceCurrencyAccountAdjustParam param = adjustment(new BigDecimal("20.00"));

        service.adjust(param);

        verify(mapper).selectForUpdate(1L, "CNY");
        verify(mapper).changeBalance(1L, new BigDecimal("20.00"), false);
        verify(flowService).appendFlow(1L, "CNY", new BigDecimal("20.00"),
                new BigDecimal("120.00"), "ADJUST", null, null);
    }

    @Test
    void failedConditionalUpdateCannotWriteAFlow() {
        when(mapper.changeBalance(1L, new BigDecimal("-80.00"), false)).thenReturn(0);

        assertThrows(CommonException.class, () -> service.adjust(adjustment(new BigDecimal("-80.00"))));

        verify(flowService, never()).appendFlow(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void mapperSqlProtectsBalanceAndAccountState() throws Exception {
        Method method = FinanceUserCurrencyAccountMapper.class.getMethod(
                "changeBalance", Long.class, BigDecimal.class, boolean.class);
        String sql = String.join(" ", method.getAnnotation(Update.class).value());

        assertTrue(sql.contains("status = 'NORMAL'"));
        assertTrue(sql.contains("IFNULL(balance, 0) + #{changeAmount} >= 0"));
    }

    private static FinanceCurrencyAccountAdjustParam adjustment(BigDecimal amount) {
        FinanceCurrencyAccountAdjustParam param = new FinanceCurrencyAccountAdjustParam();
        param.setUserId(1L);
        param.setCurrencyCode("CNY");
        param.setAmount(amount);
        return param;
    }
}
