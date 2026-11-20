/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.finance.modular.revenue.result.FinanceRevenueSummaryResult;
import vip.ql.order.api.OrderApi;
import vip.ql.order.api.result.ShopOrderAllocRangeStatResult;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceRevenueSummaryLotteryTest {

    @Mock
    private OrderApi orderApi;

    private FinanceRevenueServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FinanceRevenueServiceImpl();
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
    }

    @Test
    void summaryUsesStatusAggregatesInsteadOfLoadingPendingRows() {
        when(orderApi.settledAllocStatUpdatedBetween(any(), any()))
                .thenReturn(stat(1L, "5.00"), stat(4L, "12.00"));
        when(orderApi.allocStatBySettleStatus("PENDING")).thenReturn(stat(1L, "5.00"));
        when(orderApi.allocStatBySettleStatus("SETTLED")).thenReturn(stat(4L, "20.00"));
        when(orderApi.allocStatBySettleStatus("FAILED")).thenReturn(stat(2L, "3.00"));
        when(orderApi.countAllocDetailsCreatedSince(any())).thenReturn(9L);

        FinanceRevenueSummaryResult result = service.summary();

        assertEquals(1L, result.getTodaySettledCount());
        assertEquals(0, new BigDecimal("5.00").compareTo(result.getTodaySettledAmount()));
        assertEquals(1L, result.getPendingCount());
        assertEquals(0, new BigDecimal("5.00").compareTo(result.getPendingAmount()));
        assertEquals(4L, result.getMonthSettledCount());
        assertEquals(2L, result.getFailedCount());
        assertEquals(0, new BigDecimal("20.00").compareTo(result.getSettledAmount()));
        assertEquals(0, new BigDecimal("3.00").compareTo(result.getFailedAmount()));
        assertEquals(7L, result.getTotalCommissionCount());
        assertEquals(0, new BigDecimal("28.00").compareTo(result.getTotalCommissionAmount()));
        verify(orderApi, never()).listPendingAllocDetails();
        verify(orderApi, never()).listSettledAllocDetailsUpdatedBetween(any(), any());
        verify(orderApi, never()).pageAllocDetails(any());
        verify(orderApi, never()).sumAllocAmountBySettleStatus(any());
    }

    @Test
    void pendingSnapshotUsesStatusAggregateInsteadOfLoadingRows() {
        when(orderApi.allocStatBySettleStatus("PENDING")).thenReturn(stat(3L, "12.50"));

        FinanceRevenueSummaryResult result = service.pendingSnapshot();

        assertEquals(3L, result.getPendingCount());
        assertEquals(0, new BigDecimal("12.50").compareTo(result.getPendingAmount()));
        verify(orderApi, never()).listPendingAllocDetails();
        verify(orderApi, never()).sumAllocAmountBySettleStatus("SETTLED");
        verify(orderApi, never()).pageAllocDetails(any());
    }

    @Test
    void displayAllocRoleNamesSignInBeneficiaryCode() {
        assertEquals("盟主 · 红包签到",
                FinanceRevenueServiceImpl.displayAllocRole("custom_stationmaster", "FIRST_ORDER_LOTTERY"));
        assertEquals("盟主", FinanceRevenueServiceImpl.displayAllocRole("DIRECT_ALLIANCE", "SHOP_ORDER"));
    }

    @Test
    void excludeFirstOrderLotteryKeepsNullAndBlankRevenueType() {
        ShopOrderAllocDetail nullType = alloc(null, "2.00");
        ShopOrderAllocDetail blank = alloc("", "3.00");
        ShopOrderAllocDetail lottery = alloc("FIRST_ORDER_LOTTERY", "8.00");
        ShopOrderAllocDetail shop = alloc("SHOP_ORDER", "5.00");

        List<ShopOrderAllocDetail> kept = FinanceRevenueServiceImpl.excludeFirstOrderLottery(
                List.of(nullType, blank, lottery, shop));

        assertEquals(3, kept.size());
        assertTrue(kept.contains(nullType));
        assertTrue(kept.contains(blank));
        assertTrue(kept.contains(shop));
    }

    private static ShopOrderAllocRangeStatResult stat(long count, String amount) {
        ShopOrderAllocRangeStatResult stat = new ShopOrderAllocRangeStatResult();
        stat.setCount(count);
        stat.setAmount(new BigDecimal(amount));
        return stat;
    }

    private static ShopOrderAllocDetail alloc(String revenueType, String amount) {
        ShopOrderAllocDetail detail = new ShopOrderAllocDetail();
        detail.setRevenueType(revenueType);
        detail.setAllocAmount(new BigDecimal(amount));
        return detail;
    }
}
