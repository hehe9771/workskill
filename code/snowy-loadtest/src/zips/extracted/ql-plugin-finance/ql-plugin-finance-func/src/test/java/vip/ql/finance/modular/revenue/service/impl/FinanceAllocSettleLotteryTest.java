/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.finance.modular.revenue.enums.FinanceRevenueTypeEnum;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceAllocSettleLotteryTest {

    private static final String BIZ_TYPE_ORDER_ALLOC_REVERSAL = "ORDER_ALLOC_REVERSAL";

    @Mock
    private OrderApi orderApi;
    @Mock
    private FinanceRoleAccountService financeRoleAccountService;
    @Mock
    private FinanceRoleResolveService financeRoleResolveService;

    private FinanceAllocSettleServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FinanceAllocSettleServiceImpl();
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
        ReflectionTestUtils.setField(service, "financeRoleAccountService", financeRoleAccountService);
        ReflectionTestUtils.setField(service, "financeRoleResolveService", financeRoleResolveService);
    }

    @Test
    void stationCommissionStaysPendingUntilBuyerReceipt() {
        ShopOrderAllocDetail detail = new ShopOrderAllocDetail();
        detail.setId(11L);
        detail.setOrderId(22L);
        detail.setRevenueType("DELIVERY_ORDER");
        detail.setRoleCode("DELIVERY_STATION");
        detail.setSettleStatus("PENDING");
        detail.setAllocAmount(new BigDecimal("6.00"));
        when(orderApi.getAllocDetailById(11L)).thenReturn(detail);
        ShopOrder order = new ShopOrder();
        order.setId(22L);
        when(orderApi.getById(22L)).thenReturn(order);

        service.settleDetail(11L, "佣金冷静期结束自动结算", false);

        assertEquals("PENDING", detail.getSettleStatus());
        verify(financeRoleAccountService, never()).creditIfAbsent(any(), any(), any(), any(), any(), any());
    }

    @Test
    void firstOrderLotteryEnumValue() {
        assertEquals("FIRST_ORDER_LOTTERY", FinanceRevenueTypeEnum.FIRST_ORDER_LOTTERY.getValue());
        assertEquals("首单抽奖", FinanceRevenueTypeEnum.FIRST_ORDER_LOTTERY.getLabel());
    }

    /**
     * 抽奖佣金入过角色账户，退款冲正必须扣回并置 REVERSED，否则退款后资金漏损。
     * 冲正走 debitSubsidyGoldReversal 专用通道：同步回减 total_earned，避免「总收入」虚高。
     */
    @Test
    void reverseSettledDetailClawsBackFirstOrderLottery() {
        ShopOrderAllocDetail detail = lotteryDetail(new BigDecimal("8.00"));
        when(orderApi.getAllocDetailById(1L)).thenReturn(detail);
        when(financeRoleResolveService.resolveRoleId(9L, "MEMBER")).thenReturn(7L);

        service.reverseSettledDetail(1L, "订单退款，首单抽奖佣金追回");

        verify(financeRoleAccountService).debitSubsidyGoldReversal(eq(7L), eq(new BigDecimal("8.00")), anyString(),
                eq(BIZ_TYPE_ORDER_ALLOC_REVERSAL), eq("1"), anyString());
        verify(financeRoleAccountService, never()).debitSubsidyGold(any(), any(), any(), any(), any(), any());
        verify(orderApi).updateAllocDetail(detail);
        assertEquals("REVERSED", detail.getSettleStatus());
    }

    @Test
    void canReverseWhenRoleAccountCoversAmount() {
        ShopOrderAllocDetail detail = lotteryDetail(new BigDecimal("8.00"));
        when(orderApi.getAllocDetailById(1L)).thenReturn(detail);
        when(financeRoleAccountService.existsFlow(BIZ_TYPE_ORDER_ALLOC_REVERSAL, "1")).thenReturn(false);
        when(financeRoleResolveService.resolveRoleId(9L, "MEMBER")).thenReturn(7L);
        when(financeRoleAccountService.getByRoleId(7L)).thenReturn(accountWithBalance(new BigDecimal("10.00")));

        assertTrue(service.canReverseSettledDetail(1L));
    }

    @Test
    void cannotReverseWhenRoleAccountShort() {
        ShopOrderAllocDetail detail = lotteryDetail(new BigDecimal("8.00"));
        when(orderApi.getAllocDetailById(1L)).thenReturn(detail);
        when(financeRoleAccountService.existsFlow(BIZ_TYPE_ORDER_ALLOC_REVERSAL, "1")).thenReturn(false);
        when(financeRoleResolveService.resolveRoleId(9L, "MEMBER")).thenReturn(7L);
        when(financeRoleAccountService.getByRoleId(7L)).thenReturn(accountWithBalance(new BigDecimal("3.00")));

        assertFalse(service.canReverseSettledDetail(1L));
    }

    /** 已冲正过的业务键再冲正会被幂等跳过，不该报余额不足。 */
    @Test
    void canReverseWhenAlreadyReversedFlowExists() {
        ShopOrderAllocDetail detail = lotteryDetail(new BigDecimal("8.00"));
        when(orderApi.getAllocDetailById(1L)).thenReturn(detail);
        when(financeRoleAccountService.existsFlow(BIZ_TYPE_ORDER_ALLOC_REVERSAL, "1")).thenReturn(true);

        assertTrue(service.canReverseSettledDetail(1L));
    }

    private static ShopOrderAllocDetail lotteryDetail(BigDecimal amount) {
        ShopOrderAllocDetail detail = new ShopOrderAllocDetail();
        detail.setId(1L);
        detail.setRevenueType(FinanceRevenueTypeEnum.FIRST_ORDER_LOTTERY.getValue());
        detail.setSettleStatus("SETTLED");
        detail.setAllocAmount(amount);
        detail.setBeneficiaryUserId(9L);
        detail.setRoleCode("MEMBER");
        return detail;
    }

    private static FinanceRoleAccount accountWithBalance(BigDecimal balance) {
        FinanceRoleAccount account = new FinanceRoleAccount();
        account.setRoleId(7L);
        account.setBalance(balance);
        account.setSubsidyGold(balance);
        return account;
    }
}
