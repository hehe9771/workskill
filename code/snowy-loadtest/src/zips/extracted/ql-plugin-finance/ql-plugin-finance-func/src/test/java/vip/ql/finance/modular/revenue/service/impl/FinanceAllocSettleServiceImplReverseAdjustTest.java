/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.finance.modular.commissionadjust.service.FinanceCommissionAdjustService;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceAllocSettleServiceImplReverseAdjustTest {

    @Mock
    private OrderApi orderApi;
    @Mock
    private FinanceRoleResolveService financeRoleResolveService;
    @Mock
    private FinanceRoleAccountService financeRoleAccountService;

    @InjectMocks
    private FinanceAllocSettleServiceImpl service;

    @Test
    void reverseSettledDetail_skipsCommissionAdjust_noDebitNoUpdate() {
        ShopOrderAllocDetail detail = settledDetail(1001L, FinanceCommissionAdjustService.BIZ_TYPE,
                new BigDecimal("30.00"));
        when(orderApi.getAllocDetailById(1001L)).thenReturn(detail);

        service.reverseSettledDetail(1001L, "订单退款，收益冲正");

        verify(financeRoleResolveService, never()).resolveRoleId(any(), anyString());
        verify(financeRoleAccountService, never()).debit(org.mockito.ArgumentMatchers.any(), any(), anyString(), anyString(),
                anyString(), anyString());
        verify(orderApi, never()).updateAllocDetail(any());
    }

    @Test
    void reverseSettledDetail_normalRevenueType_debitsOnce() {
        ShopOrderAllocDetail detail = settledDetail(1002L, "ORDER", new BigDecimal("12.50"));
        when(orderApi.getAllocDetailById(1002L)).thenReturn(detail);
        when(financeRoleResolveService.resolveRoleId(1L, "providerA")).thenReturn(1L);

        service.reverseSettledDetail(1002L, "订单退款，收益冲正");

        // 冲正走 debitReversal 专用通道：同步回减 total_earned，避免「总收入」虚高
        verify(financeRoleAccountService, times(1)).debitReversal(eq(1L),
                eq(new BigDecimal("12.50")),
                eq(FinanceRoleFlowSceneEnum.SETTLE.getValue()),
                eq("ORDER_ALLOC_REVERSAL"),
                eq("1002"),
                eq("订单退款，收益冲正"));
        verify(financeRoleAccountService, never()).debit(any(), any(), anyString(), anyString(),
                anyString(), anyString());
        verify(orderApi, times(1)).updateAllocDetail(detail);
    }

    private static ShopOrderAllocDetail settledDetail(Long id, String revenueType, BigDecimal amount) {
        ShopOrderAllocDetail detail = new ShopOrderAllocDetail();
        detail.setId(id);
        detail.setSettleStatus("SETTLED");
        detail.setRevenueType(revenueType);
        detail.setAllocAmount(amount);
        detail.setBeneficiaryUserId(1L);
        detail.setRoleCode("providerA");
        return detail;
    }
}
