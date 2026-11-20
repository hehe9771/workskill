/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.provider;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConvertService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FinanceCurrencyConvertApiProviderTest {

    @Test
    void toCurrencyQtyDelegates() {
        FinanceCurrencyConvertService service = mock(FinanceCurrencyConvertService.class);
        when(service.toCurrencyQty("BALANCE", new BigDecimal("10.00"))).thenReturn(new BigDecimal("5.00"));
        FinanceCurrencyConvertApiProvider provider = new FinanceCurrencyConvertApiProvider();
        ReflectionTestUtils.setField(provider, "financeCurrencyConvertService", service);
        assertEquals(0, new BigDecimal("5.00").compareTo(provider.toCurrencyQty("BALANCE", new BigDecimal("10.00"))));
    }
}
