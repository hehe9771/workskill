package vip.ql.finance.modular.dashboard.service.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConvertService;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceDashboardPointsCostSupportTest {

    @Test
    void sumPointsCostUsesConversionRate() {
        FinanceCurrencyConvertService convertService = mock(FinanceCurrencyConvertService.class);
        when(convertService.toRmb(eq("POINTS"), eq(BigDecimal.ONE))).thenReturn(new BigDecimal("0.50"));
        when(convertService.toRmb(eq("POINTS"), any(BigDecimal.class))).thenAnswer(inv -> {
            BigDecimal qty = inv.getArgument(1);
            return qty.multiply(new BigDecimal("0.50"));
        });

        Function<BigDecimal, BigDecimal> pointsToRmb =
                FinanceDashboardPointsCostSupport.dashboardPointsToRmb(convertService);

        ShopOrder o1 = new ShopOrder();
        o1.setPointsAmount(100);
        ShopOrder o2 = new ShopOrder();
        o2.setPointsAmount(200);

        BigDecimal total = FinanceDashboardPointsCostSupport.sumPointsCost(List.of(o1, o2), pointsToRmb);
        assertEquals(0, new BigDecimal("150.00").compareTo(total));
        verify(convertService, times(1)).toRmb("POINTS", new BigDecimal("300"));
    }

    @Test
    void sumPointsCostDegradesToOneToOneWhenPointsMissing() {
        FinanceCurrencyConvertService convertService = mock(FinanceCurrencyConvertService.class);
        when(convertService.toRmb(eq("POINTS"), any(BigDecimal.class)))
                .thenThrow(new CommonException("货币配置不存在，currencyCode值为：{}", "POINTS"));

        Function<BigDecimal, BigDecimal> pointsToRmb =
                FinanceDashboardPointsCostSupport.dashboardPointsToRmb(convertService);

        ShopOrder o1 = new ShopOrder();
        o1.setPointsAmount(100);
        ShopOrder o2 = new ShopOrder();
        o2.setPointsAmount(null);

        BigDecimal total = FinanceDashboardPointsCostSupport.sumPointsCost(List.of(o1, o2), pointsToRmb);
        assertEquals(0, new BigDecimal("100.00").compareTo(total));
    }

    @Test
    void fallbackPointsToRmbScalesToTwoDecimals() {
        assertEquals(0, new BigDecimal("12.35").compareTo(
                FinanceDashboardPointsCostSupport.fallbackPointsToRmb(new BigDecimal("12.3456"))));
    }
}
