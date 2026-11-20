package vip.ql.finance.modular.currency.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceCurrencyConvertServiceImplTest {

    @Mock
    FinanceCurrencyConfigService configService;

    @InjectMocks
    FinanceCurrencyConvertServiceImpl convertService;

    @Test
    void normalizeCode_mapsCnyToBalance() {
        assertEquals("BALANCE", convertService.normalizeCode("cny"));
        assertEquals("VOUCHER", convertService.normalizeCode(" voucher "));
    }

    @Test
    void toRmb_voucherRoundsDownSoQtyTimesRateNeverAsksForMore() {
        FinanceCurrencyConfig cfg = enabled("VOUCHER", new BigDecimal("0.5"), 2);
        when(configService.queryByCode("VOUCHER")).thenReturn(cfg);
        assertEquals(new BigDecimal("0.69"), convertService.toRmb("VOUCHER", new BigDecimal("1.39")));
        assertEquals(new BigDecimal("1.38"), convertService.toCurrencyQty("VOUCHER", new BigDecimal("0.69")));
    }

    @Test
    void toRmb_balanceStillRoundsHalfUp() {
        FinanceCurrencyConfig cfg = enabled("BALANCE", new BigDecimal("0.5"), 2);
        when(configService.queryByCode("BALANCE")).thenReturn(cfg);
        assertEquals(new BigDecimal("0.70"), convertService.toRmb("BALANCE", new BigDecimal("1.39")));
    }

    @Test
    void toRmb_multipliesRate() {
        FinanceCurrencyConfig cfg = enabled("VOUCHER", new BigDecimal("0.10"), 2);
        when(configService.queryByCode("VOUCHER")).thenReturn(cfg);
        assertEquals(new BigDecimal("5.00"), convertService.toRmb("VOUCHER", new BigDecimal("50")));
    }

    @Test
    void toCurrencyQty_dividesRate() {
        FinanceCurrencyConfig cfg = enabled("VOUCHER", new BigDecimal("0.10"), 2);
        when(configService.queryByCode("VOUCHER")).thenReturn(cfg);
        assertEquals(new BigDecimal("50.00"), convertService.toCurrencyQty("VOUCHER", new BigDecimal("5.00")));
    }

    @Test
    void toCurrencyQty_zeroUsesConfiguredPrecision() {
        FinanceCurrencyConfig cfg = enabled("VOUCHER", new BigDecimal("0.10"), 4);
        when(configService.queryByCode("VOUCHER")).thenReturn(cfg);
        assertEquals(new BigDecimal("0.0000"), convertService.toCurrencyQty("VOUCHER", BigDecimal.ZERO));
    }

    @Test
    void toRmb_rejectsDisabledOrBadRate() {
        FinanceCurrencyConfig cfg = enabled("POINTS", BigDecimal.ZERO, 0);
        cfg.setStatus("DISABLE");
        when(configService.queryByCode("POINTS")).thenReturn(cfg);
        assertThrows(CommonException.class, () -> convertService.toRmb("POINTS", BigDecimal.ONE));
    }

    private static FinanceCurrencyConfig enabled(String code, BigDecimal rate, int precision) {
        FinanceCurrencyConfig c = new FinanceCurrencyConfig();
        c.setCurrencyCode(code);
        c.setConversionRate(rate);
        c.setDocPrecision(precision);
        c.setStatus("ENABLE");
        return c;
    }
}
