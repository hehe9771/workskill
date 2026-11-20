package vip.ql.pay.core.channel.handler;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.api.MemberUserExtApi;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceCurrencyConvertApi;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.enums.PayYesNoEnum;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderRefund;
import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderRefundService;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.service.impl.PayOrderRefundServiceImpl;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BalancePayChannelHandlerTest {

    private MemberUserExtApi memberUserExtApi;
    private FinanceCurrencyConvertApi financeCurrencyConvertApi;
    private OrderApi orderApi;
    private PayOrderService payOrderService;
    private PayOrderRefundService payOrderRefundService;
    private BalancePayChannelHandler handler;

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                PayOrderRefund.class);
    }

    @BeforeEach
    void setUp() {
        memberUserExtApi = mock(MemberUserExtApi.class);
        financeCurrencyConvertApi = mock(FinanceCurrencyConvertApi.class);
        orderApi = mock(OrderApi.class);
        payOrderService = mock(PayOrderService.class);
        payOrderRefundService = spy(new PayOrderRefundServiceImpl());
        doReturn(true).when(payOrderRefundService).save(any());
        doReturn(null).when(payOrderRefundService).findByRefundNo(anyString());
        doNothing().when(payOrderRefundService).updateRequestRaw(anyString(), anyString());
        doNothing().when(payOrderRefundService).updateChannelResult(anyString(), any(), any(), anyString(), any());
        PayRefundApplyHelper helper = new PayRefundApplyHelper();
        ReflectionTestUtils.setField(helper, "payOrderRefundService", payOrderRefundService);
        handler = new BalancePayChannelHandler();
        ReflectionTestUtils.setField(handler, "memberUserExtApi", memberUserExtApi);
        ReflectionTestUtils.setField(handler, "financeCurrencyConvertApi", financeCurrencyConvertApi);
        ReflectionTestUtils.setField(handler, "orderApi", orderApi);
        ReflectionTestUtils.setField(handler, "payOrderService", payOrderService);
        ReflectionTestUtils.setField(handler, "payRefundApplyHelper", helper);
        when(payOrderService.updateById(any(PayOrder.class))).thenReturn(true);
    }

    @Test
    void platformIsBalance() {
        assertEquals("BALANCE", handler.platform());
    }

    @Test
    void payDeductsPayerBalanceAndReturnsPaid() {
        PayOrder payOrder = payOrder("NO-1", "10.00", null);
        payOrder.setPayAccount("1");
        ShopOrder shopOrder = shopOrder(1L, "NO-1", 1001L);
        when(orderApi.getById(1L)).thenReturn(shopOrder);
        when(financeCurrencyConvertApi.toCurrencyQty("BALANCE", new BigDecimal("10.00")))
                .thenReturn(new BigDecimal("5.00"));
        doNothing().when(memberUserExtApi)
                .consumeBalanceForOrder(eq(2002L), eq(new BigDecimal("5.00")),
                        eq(1L), eq("NO-1"), eq("订单支付-NO-1"));

        PayPrepareParam param = new PayPrepareParam();
        param.setPayUserId("2002");

        PayChannelPayResult result = handler.pay(payOrder, param);

        assertTrue(Boolean.TRUE.equals(result.getPaid()));
        assertEquals("BALANCE", result.getInvokeType());
        assertEquals("BALNO-1", result.getThirdTradeNo());
        verify(financeCurrencyConvertApi).toCurrencyQty("BALANCE", new BigDecimal("10.00"));
        assertEquals(0, new BigDecimal("5.00").compareTo(payOrder.getBalanceQty()));
        verify(payOrderService).updateById(payOrder);
        verify(memberUserExtApi).consumeBalanceForOrder(eq(2002L), eq(new BigDecimal("5.00")),
                eq(1L), eq("NO-1"), eq("订单支付-NO-1"));
        InOrder paidOrder = inOrder(memberUserExtApi, payOrderService);
        paidOrder.verify(memberUserExtApi).consumeBalanceForOrder(eq(2002L), eq(new BigDecimal("5.00")),
                eq(1L), eq("NO-1"), eq("订单支付-NO-1"));
        paidOrder.verify(payOrderService).updateById(payOrder);
    }

    @Test
    void payResolvesShopOrderByOrderNoWhenBizIdMissing() {
        PayOrder payOrder = payOrder("NO-9", "3.50", "1009");
        when(orderApi.getByOrderNo("NO-9")).thenReturn(shopOrder(9L, "NO-9", 1009L));
        when(financeCurrencyConvertApi.toCurrencyQty("BALANCE", new BigDecimal("3.50")))
                .thenReturn(new BigDecimal("3.50"));

        PayChannelPayResult result = handler.pay(payOrder, null);

        assertTrue(result.getPaid());
        verify(memberUserExtApi).consumeBalanceForOrder(eq(1009L), eq(new BigDecimal("3.50")),
                eq(9L), eq("NO-9"), eq("订单支付-NO-9"));
    }

    @Test
    void paySkipsDeductWhenAmountIsZero() {
        PayOrder payOrder = payOrder("NO-0", "0.00", "1001");
        when(orderApi.getByOrderNo("NO-0")).thenReturn(shopOrder(0L, "NO-0", 1001L));

        PayChannelPayResult result = handler.pay(payOrder, null);

        assertTrue(result.getPaid());
        verify(memberUserExtApi, never()).consumeBalanceForOrder(any(), any(), any(), any(), any());
    }

    @Test
    void payFailsWhenPayerMissing() {
        PayOrder payOrder = payOrder("NO-1", "1.00", null);
        when(orderApi.getByOrderNo("NO-1")).thenReturn(shopOrder(1L, "NO-1", 1001L));

        assertThrows(CommonException.class, () -> handler.pay(payOrder, new PayPrepareParam()));
        verify(memberUserExtApi, never()).consumeBalanceForOrder(any(), any(), any(), any(), any());
    }

    @Test
    void payDeductsBalanceWhenBizOrderIsNotShopOrder() {
        PayOrder payOrder = payOrder("AGENT_DEP_2087813801567547394", "20000.00", "7001");
        payOrder.setPayAccount("2087813801567547394");
        payOrder.setSubject("区域代理订金-AG001");
        when(orderApi.getById(2087813801567547394L)).thenReturn(null);
        when(orderApi.getByOrderNo("AGENT_DEP_2087813801567547394")).thenReturn(null);
        when(financeCurrencyConvertApi.toCurrencyQty("BALANCE", new BigDecimal("20000.00")))
                .thenReturn(new BigDecimal("20000.00"));

        PayChannelPayResult result = handler.pay(payOrder, null);

        assertTrue(result.getPaid());
        verify(memberUserExtApi).consumeBalanceForOrder(eq(7001L), eq(new BigDecimal("20000.00")),
                eq(2087813801567547394L), eq("AGENT_DEP_2087813801567547394"),
                eq("区域代理订金-AG001"));
    }

    @Test
    void refundWithoutShopOrderRefundsPayer() {
        PayOrder payOrder = payOrder("AGENT_DEP_r1", "20000.00", "7001");
        payOrder.setPayAccount("8001");
        payOrder.setSubject("区域代理订金-AG001");
        payOrder.setBalanceQty(new BigDecimal("20000.00"));
        when(orderApi.getById(8001L)).thenReturn(null);
        when(orderApi.getByOrderNo("AGENT_DEP_r1")).thenReturn(null);

        handler.refund(payOrder, "20000.00");

        verify(memberUserExtApi).refundBalanceForOrder(eq(7001L),
                argThat(qty -> qty.compareTo(new BigDecimal("20000.00")) == 0),
                eq(8001L), eq("AGENT_DEP_r1"), eq("余额退款-AGENT_DEP_r1"), anyString());
        assertEquals(PayYesNoEnum.Y.getValue(), payOrder.getHasRefund());
        verify(payOrderService).updateById(payOrder);
    }

    @Test
    void refundInsertsPendingRowEvenWhenWalletSucceeds() {
        PayOrder payOrder = payOrder("NO-1", "20.00", "2002");
        payOrder.setPayAccount("1");
        payOrder.setBalanceQty(new BigDecimal("10.00"));
        when(orderApi.getById(1L)).thenReturn(shopOrder(1L, "NO-1", 1001L));

        handler.refund(payOrder, "8.00");

        InOrder sequence = inOrder(payOrderRefundService, memberUserExtApi);
        sequence.verify(payOrderRefundService).insertPending(eq(payOrder), anyString(), eq("8.00"),
                argThat(raw -> raw.contains("\"userId\":\"2002\"")
                        && raw.contains("\"qty\"")
                        && raw.contains("\"remark\":\"订单退款-NO-1\"")));
        sequence.verify(memberUserExtApi).refundBalanceForOrder(eq(2002L),
                argThat(qty -> qty.compareTo(new BigDecimal("4.00")) == 0),
                eq(1L), eq("NO-1"), eq("订单退款-NO-1"), anyString());
        verify(payOrderRefundService).save(argThat(row -> {
            PayOrderRefund refund = (PayOrderRefund) row;
            return PayOrderRefundStatusEnum.REFUND_PENDING.getValue().equals(refund.getRefundStatus())
                    && "8.00".equals(refund.getRefundAmount())
                    && refund.getRefundReqRaw() != null
                    && refund.getRefundReqRaw().contains("\"userId\":\"2002\"")
                    && refund.getRefundReqRaw().contains("\"qty\"")
                    && refund.getRefundReqRaw().contains("\"remark\":\"订单退款-NO-1\"");
        }));
    }

    @Test
    void refundUsesStoredDeductedQuantityWhenRateLaterChanges() {
        PayOrder payOrder = payOrder("NO-1", "20.00", "2002");
        payOrder.setPayAccount("1");
        payOrder.setBalanceQty(new BigDecimal("10.00"));
        when(orderApi.getById(1L)).thenReturn(shopOrder(1L, "NO-1", 1001L));

        handler.refund(payOrder, "8.00");

        verify(financeCurrencyConvertApi, never()).toCurrencyQty(any(), any());
        verify(memberUserExtApi).refundBalanceForOrder(eq(2002L),
                argThat(qty -> qty.compareTo(new BigDecimal("4.00")) == 0),
                eq(1L), eq("NO-1"), eq("订单退款-NO-1"), anyString());
        assertEquals(PayYesNoEnum.Y.getValue(), payOrder.getHasRefund());
        verify(payOrderService).updateById(payOrder);
    }

    @Test
    void refundFailsWhenHasRefundFlagPersistFails() {
        PayOrder payOrder = payOrder("NO-1", "20.00", "2002");
        payOrder.setPayAccount("1");
        payOrder.setBalanceQty(new BigDecimal("10.00"));
        when(orderApi.getById(1L)).thenReturn(shopOrder(1L, "NO-1", 1001L));
        when(payOrderService.updateById(any(PayOrder.class))).thenReturn(false);

        assertThrows(CommonException.class, () -> handler.refund(payOrder, "8.00"));

        verify(payOrderService).updateById(payOrder);
        verify(payOrderRefundService).updateChannelResult(anyString(), any(), anyString(),
                eq(PayOrderRefundStatusEnum.REFUND_FAIL.getValue()), any());
    }

    @Test
    void parseNotifyUnsupported() {
        assertThrows(UnsupportedOperationException.class, () -> handler.parseNotify("{}"));
    }

    private static PayOrder payOrder(String outTradeNo, String amount, String payUserId) {
        PayOrder payOrder = new PayOrder();
        payOrder.setOutTradeNo(outTradeNo);
        payOrder.setOrderAmount(amount);
        payOrder.setPayUserId(payUserId);
        payOrder.setPayPlatform("BALANCE");
        return payOrder;
    }

    private static ShopOrder shopOrder(Long id, String orderNo, Long userId) {
        ShopOrder order = new ShopOrder();
        order.setId(id);
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        return order;
    }
}
