/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.api.event.PayClosedOrderPaidEvent;
import vip.ql.pay.api.pojo.PayCreateParam;
import vip.ql.pay.api.pojo.PayPrepareResult;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.channel.PayChannelRegistry;
import vip.ql.pay.core.util.PayNotifySecurityUtils;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.mapper.PayMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.channel.service.PayQuotaDayService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.mapper.PayOrderMapper;
import vip.ql.pay.modular.order.param.PayOrderIdParam;
import vip.ql.pay.modular.order.param.PayOrderRefundParam;
import vip.ql.pay.modular.order.service.PayOrderRefundService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayOrderQuotaLifecycleTest {

    private PayQuotaDayService quota;
    private PayRouteRuleMapper ruleMapper;
    private PayMerchantMapper merchantMapper;
    private CommonCacheOperator cache;
    private ApplicationEventPublisher publisher;
    private PayChannelRegistry registry;
    private PayOrderMapper orderMapper;
    private PayOrderRefundService refundService;
    private PayOrderServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                PayOrder.class);
    }

    @BeforeEach
    void setUp() {
        quota = mock(PayQuotaDayService.class);
        ruleMapper = mock(PayRouteRuleMapper.class);
        merchantMapper = mock(PayMerchantMapper.class);
        cache = mock(CommonCacheOperator.class);
        publisher = mock(ApplicationEventPublisher.class);
        registry = mock(PayChannelRegistry.class);
        orderMapper = mock(PayOrderMapper.class);
        refundService = mock(PayOrderRefundService.class);
        when(refundService.sumActiveRefund(anyLong())).thenReturn(BigDecimal.ZERO);
        service = spy(new PayOrderServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", orderMapper);
        ReflectionTestUtils.setField(service, "payOrderRefundService", refundService);
        ReflectionTestUtils.setField(service, "payQuotaDayService", quota);
        ReflectionTestUtils.setField(service, "payRouteRuleMapper", ruleMapper);
        ReflectionTestUtils.setField(service, "payMerchantMapper", merchantMapper);
        ReflectionTestUtils.setField(service, "commonCacheOperator", cache);
        ReflectionTestUtils.setField(service, "applicationEventPublisher", publisher);
        ReflectionTestUtils.setField(service, "payChannelRegistry", registry);

        PayRouteRule rule = new PayRouteRule();
        rule.setId(1L);
        rule.setDailyQuota(new BigDecimal("100"));
        when(ruleMapper.selectById(1L)).thenReturn(rule);
        PayMerchant merchant = new PayMerchant();
        merchant.setId(1L);
        merchant.setDailyQuota(new BigDecimal("50"));
        when(merchantMapper.selectById(1L)).thenReturn(merchant);
        when(quota.tryReserve(any(), any(), any(), any(), any())).thenReturn(true);
    }

    @Test
    void createOrderByApiReservesRuleAndMerchantQuota() {
        doReturn(null).when(service).queryByOutTradeNo("OT-1");
        doAnswer(invocation -> {
            PayOrder order = invocation.getArgument(0);
            order.setId(1L);
            return true;
        }).when(service).save(any(PayOrder.class));

        PayOrder created = service.createOrderByApi(createParam());

        assertEquals(1L, created.getRouteRuleId());
        assertEquals(1L, created.getPayMerchantId());
        verify(quota).tryReserve(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                eq(new BigDecimal("100")), eq(new BigDecimal("10.00")));
        verify(quota).tryReserve(eq("-1"), eq(PayQuotaDayService.MERCHANT), eq(1L),
                eq(new BigDecimal("50")), eq(new BigDecimal("10.00")));
    }

    @Test
    void createOrderByApiThrowsWhenReserveFails() {
        doReturn(null).when(service).queryByOutTradeNo("OT-1");
        doAnswer(invocation -> {
            PayOrder order = invocation.getArgument(0);
            order.setId(1L);
            return true;
        }).when(service).save(any(PayOrder.class));
        when(quota.tryReserve(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                any(), any())).thenReturn(false);

        CommonException ex = assertThrows(CommonException.class, () -> service.createOrderByApi(createParam()));

        assertEquals("当前支付通道暂不可用", ex.getMsg());
    }

    @Test
    void applyPayNotifyConfirmsQuotaOnSuccess() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());

        boolean ok = service.applyPayNotify(successNotify());

        assertEquals(true, ok);
        verifyConfirmedOnce();
        verifyNeverReleased();
    }

    @Test
    void preparePayReturnsLaunchingWhenLockIsHeld() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        when(cache.putIfAbsent(eq("pay-prepare-lock:OT-1"), anyString(), eq(60L))).thenReturn(false);

        PayPrepareResult result = service.preparePay("OT-1", null);

        assertEquals(Boolean.TRUE, result.getLaunching());
        assertEquals(Boolean.FALSE, result.getPaid());
        verify(registry, never()).getRequired(anyString());
    }

    @Test
    void preparePayCallsChannelOnceAndReleasesOwnLockOnFailure() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        when(cache.putIfAbsent(eq("pay-prepare-lock:OT-1"), anyString(), eq(60L))).thenReturn(true);
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);
        when(handler.pay(eq(order), any())).thenThrow(new CommonException("channel down"));

        assertThrows(CommonException.class, () -> service.preparePay("OT-1", null));

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(cache).putIfAbsent(eq("pay-prepare-lock:OT-1"), token.capture(), eq(60L));
        assertTrue(token.getValue() != null && !"1".equals(token.getValue()));
        verify(cache).removeIfValue("pay-prepare-lock:OT-1", token.getValue());
        verify(cache, never()).remove(anyString());
        verify(handler, times(1)).pay(eq(order), any());
    }

    @Test
    void preparePayKeepsLockAfterChannelAccepts() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        when(cache.putIfAbsent(eq("pay-prepare-lock:OT-1"), anyString(), eq(60L))).thenReturn(true);
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);
        when(handler.pay(eq(order), any())).thenReturn(PayChannelPayResult.builder()
                .paid(false)
                .thirdTradeNo("THIRD-1")
                .rawBody("{\"ok\":true}")
                .build());
        doReturn(true).when(service).updateById(any(PayOrder.class));

        PayPrepareResult result = service.preparePay("OT-1", null);

        assertEquals(Boolean.FALSE, result.getPaid());
        verify(handler, times(1)).pay(eq(order), any());
        verify(cache, never()).removeIfValue(anyString(), anyString());
        verify(cache, never()).remove(anyString());
    }

    @Test
    void prepareAlreadyPaidDoesNotConfirmQuota() {
        PayOrder order = pendingOrder();
        order.setPayStatus("SUCCESS");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");

        service.preparePay("OT-1", null);

        verifyNeverConfirmed();
    }

    @Test
    void notifyThenPrepareConfirmsQuotaOnce() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());

        assertEquals(true, service.applyPayNotify(successNotify()));
        order.setPayStatus("SUCCESS");
        service.preparePay("OT-1", null);

        verifyConfirmedOnce();
    }

    @Test
    void closeByOutTradeNoReleasesQuota() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).updateById(any(PayOrder.class));
        doReturn(true).when(service).update(any());

        service.closeByOutTradeNo("OT-1");

        verifyReleasedOnce();
    }

    @Test
    void secondCloseDoesNotReleaseAgain() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).updateById(any(PayOrder.class));
        doReturn(true).when(service).update(any());

        service.closeByOutTradeNo("OT-1");
        order.setPayStatus(PayOrderPayStatusEnum.TRADE_CLOSED.getValue());
        service.closeByOutTradeNo("OT-1");

        verifyReleasedOnce();
        verify(quota, times(1)).release(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
        verify(quota, times(1)).release(eq("-1"), eq(PayQuotaDayService.MERCHANT), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
    }

    @Test
    void closeListReleasesQuotaOnLocalClose() {
        PayOrder order = pendingOrder();
        doReturn(List.of(order)).when(service).listByIds(any());
        doReturn(order).when(service).queryEntity(1L);
        doNothing().when(service).sync(any());
        doReturn(true).when(service).updateById(any(PayOrder.class));
        doReturn(true).when(service).update(any());

        PayOrderIdParam idParam = new PayOrderIdParam();
        idParam.setId(1L);
        service.close(List.of(idParam));

        verifyReleasedOnce();
    }

    @Test
    void channelCloseSuccessReleasesQuota() {
        PayOrder order = pendingOrder();
        order.setPayStatus("USERPAYING");
        order.setThirdTradeNo("TN-1");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);

        service.closeByOutTradeNo("OT-1");

        InOrder inOrder = inOrder(handler, service, quota);
        inOrder.verify(handler).close(order);
        inOrder.verify(service).update(any());
        verifyReleasedOnce();
    }

    @Test
    void channelCloseThrowStillClosesLocalOrder() {
        PayOrder order = pendingOrder();
        order.setPayStatus("USERPAYING");
        order.setThirdTradeNo("TN-1");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);
        doThrow(new CommonException("关单失败")).when(handler).close(order);

        // 通道关单失败不能挡住业务关单，到账兜底交给 applyPayNotify 的已关单分支
        service.closeByOutTradeNo("OT-1");

        verify(handler).close(order);
        verify(service).update(any());
        verifyReleasedOnce();
    }

    @Test
    void channelCloseSuccessThenReleaseThrowPropagates() {
        PayOrder order = pendingOrder();
        order.setPayStatus("USERPAYING");
        order.setThirdTradeNo("TN-1");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);
        doThrow(new RuntimeException("quota release failed"))
                .when(quota).release(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                        eq(new BigDecimal("10.00")), any(LocalDate.class));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.closeByOutTradeNo("OT-1"));
        assertEquals("quota release failed", ex.getMessage());

        InOrder inOrder = inOrder(handler, service, quota);
        inOrder.verify(handler).close(order);
        inOrder.verify(service).update(any());
        inOrder.verify(quota).release(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
        // @Transactional(rollbackFor=Exception.class) on closeByOutTradeNo rolls back tryMarkClosed
        verify(quota, never()).release(eq("-1"), eq(PayQuotaDayService.MERCHANT), eq(1L),
                any(), any());
    }

    @Test
    void channelCloseCasFalseDoesNotReleaseQuota() {
        PayOrder order = pendingOrder();
        order.setPayStatus("USERPAYING");
        order.setThirdTradeNo("TN-1");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(false).when(service).update(any());
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);

        service.closeByOutTradeNo("OT-1");

        InOrder inOrder = inOrder(handler, service);
        inOrder.verify(handler).close(order);
        inOrder.verify(service).update(any());
        verifyNeverReleased();
    }

    @Test
    void applyPayNotifyReleasesQuotaOnPayFail() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());

        service.applyPayNotify(failNotify("OT-1:PAYERROR"));

        verifyReleasedOnce();
        verifyNeverConfirmed();
    }

    @Test
    void applyPayNotifyReleasesQuotaOnTradeClosed() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());

        service.applyPayNotify(failNotifyWithStatus("OT-1:TRADE_CLOSED", "TRADE_CLOSED"));

        verifyReleasedOnce();
        verifyNeverConfirmed();
    }

    @Test
    void applyPayNotifyPendingWaitBuyerPayDoesNotReleaseOrConfirm() {
        assertPendingNotifyIgnored("WAIT_BUYER_PAY");
    }

    @Test
    void applyPayNotifyPendingUserPayingDoesNotReleaseOrConfirm() {
        assertPendingNotifyIgnored("USERPAYING");
    }

    @Test
    void applyPayNotifyPendingNotPayDoesNotReleaseOrConfirm() {
        assertPendingNotifyIgnored("NOTPAY");
    }

    @Test
    void applyPayNotifyConfirmThrowDoesNotWriteReplayKey() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());
        doThrow(new RuntimeException("quota confirm failed"))
                .when(quota).confirm(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                        eq(new BigDecimal("10.00")), any(LocalDate.class));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.applyPayNotify(successNotify()));
        assertEquals("quota confirm failed", ex.getMessage());

        verify(cache, never()).put(anyString(), eq("1"), anyLong());
    }

    @Test
    void applyPayNotifyFailReleaseThrowDoesNotWriteReplayKey() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());
        doThrow(new RuntimeException("quota release failed"))
                .when(quota).release(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                        eq(new BigDecimal("10.00")), any(LocalDate.class));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.applyPayNotify(failNotifyWithStatus("OT-1:PAYERROR", "PAYERROR")));
        assertEquals("quota release failed", ex.getMessage());

        verify(cache, never()).put(anyString(), eq("1"), anyLong());
    }

    @Test
    void applyPayNotifySuccessOnTradeClosedRefundsWithoutConfirmOrRelease() {
        assertClosedOrderPaymentRefunded(PayOrderPayStatusEnum.TRADE_CLOSED.getValue());
    }

    @Test
    void applyPayNotifySuccessOnPayErrorRefundsWithoutConfirmOrRelease() {
        assertClosedOrderPaymentRefunded("PAYERROR");
    }

    /** 关单终态收到成功回调：不入账不确认额度，但要留痕并发事件去原路退回 */
    private void assertClosedOrderPaymentRefunded(String payStatus) {
        PayOrder order = pendingOrder();
        order.setPayStatus(payStatus);
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(false).when(service).update(any());

        assertEquals(true, service.applyPayNotify(successNotify()));

        verifyNeverConfirmed();
        verifyNeverReleased();
        verify(cache).put(anyString(), eq("1"), anyLong());
        ArgumentCaptor<PayClosedOrderPaidEvent> event = ArgumentCaptor.forClass(PayClosedOrderPaidEvent.class);
        verify(publisher).publishEvent(event.capture());
        PayClosedOrderPaidEvent paid = event.getValue();
        assertEquals("OT-1", paid.getOutTradeNo());
        assertEquals("TN-1", paid.getTradeNo());
        assertEquals("10.00", paid.getPayAmount());
    }

    @Test
    void refundClosedOrderPaymentSkipsWhenAlreadyRefunded() {
        PayOrder order = pendingOrder();
        order.setPayStatus(PayOrderPayStatusEnum.TRADE_CLOSED.getValue());
        order.setHasRefund("Y");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);

        service.refundClosedOrderPayment("OT-1", "10.00");

        verify(handler, never()).refund(any(), anyString());
    }

    @Test
    void refundClosedOrderPaymentRefundsChannelWithFixedRefundNo() {
        PayOrder order = pendingOrder();
        order.setPayStatus(PayOrderPayStatusEnum.TRADE_CLOSED.getValue());
        order.setPayAmount("10.00");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        when(orderMapper.selectByIdForUpdate(1L)).thenReturn(order);
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);

        service.refundClosedOrderPayment("OT-1", "10.00");

        verify(handler).refund(order, "10.00");
        // 通道重复回调只退一笔：退款单号固定带 -CLOSED 后缀
        verify(refundService, atLeastOnce()).findByRefundNo("OT-1-CLOSED");
        verifyNeverReleased();
        verifyNeverConfirmed();
    }

    @Test
    void applyPayNotifyAlreadyPaidWritesReplayKey() {
        PayOrder order = pendingOrder();
        order.setPayStatus("SUCCESS");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");

        assertEquals(true, service.applyPayNotify(successNotify()));

        verifyNeverConfirmed();
        verify(service, never()).update(any());
        verify(cache).put(anyString(), eq("1"), anyLong());
    }

    @Test
    void applyPayNotifySuccessWritesReplayKeyAfterConfirm() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());

        service.applyPayNotify(successNotify());

        InOrder inOrder = inOrder(quota, cache);
        inOrder.verify(quota).confirm(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
        inOrder.verify(quota).confirm(eq("-1"), eq(PayQuotaDayService.MERCHANT), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
        inOrder.verify(cache).put(anyString(), eq("1"), anyLong());
    }

    @Test
    void secondFailNotifyDoesNotReleaseAgain() {
        PayOrder order = pendingOrder();
        order.setPayStatus("PAYERROR");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());

        service.applyPayNotify(failNotify("OT-1:PAYERROR:2"));

        verifyNeverReleased();
        verifyNeverConfirmed();
    }

    @Test
    void failCasUpdateFalseDoesNotReleaseQuota() {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(false).when(service).update(any());

        service.applyPayNotify(failNotify("OT-1:PAYERROR"));

        verifyNeverReleased();
    }

    @Test
    void createOrderByApiReleasesRuleWhenMerchantReserveFails() {
        doReturn(null).when(service).queryByOutTradeNo("OT-1");
        doAnswer(invocation -> {
            PayOrder order = invocation.getArgument(0);
            order.setId(1L);
            return true;
        }).when(service).save(any(PayOrder.class));
        when(quota.tryReserve(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                any(), any())).thenReturn(true);
        when(quota.tryReserve(eq("-1"), eq(PayQuotaDayService.MERCHANT), eq(1L),
                any(), any())).thenReturn(false);

        CommonException ex = assertThrows(CommonException.class, () -> service.createOrderByApi(createParam()));

        assertEquals("当前支付通道暂不可用", ex.getMsg());
        verify(quota).release(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                eq(new BigDecimal("10.00")));
        verify(quota, never()).release(eq("-1"), eq(PayQuotaDayService.MERCHANT), eq(1L),
                any(), any());
    }

    @Test
    void refundNeverReleasesOrConfirmsQuota() {
        PayOrder order = pendingOrder();
        order.setPayStatus("SUCCESS");
        doReturn(order).when(service).queryEntity(1L);
        doNothing().when(service).sync(any());
        when(orderMapper.selectByIdForUpdate(1L)).thenReturn(order);
        PayChannelHandler handler = mock(PayChannelHandler.class);
        when(registry.getRequired("WXPAY")).thenReturn(handler);

        PayOrderRefundParam refundParam = new PayOrderRefundParam();
        refundParam.setId(1L);
        refundParam.setRefundAmount("10.00");
        service.doRefund(refundParam);

        verify(handler).refund(order, "10.00");
        verifyNeverReleased();
        verifyNeverConfirmed();
        verify(quota, never()).tryReserve(any(), any(), any(), any(), any());
    }

    @Test
    void applyRefundNotifyNeverReleasesQuota() {
        PayOrder order = pendingOrder();
        order.setPayStatus("SUCCESS");
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).updateById(any(PayOrder.class));
        when(refundService.findLatestPendingByOutTradeNo("OT-1")).thenReturn(null);

        service.applyRefundNotify(PayChannelNotifyResult.builder()
                .verified(true)
                .success(true)
                .outTradeNo("OT-1")
                .rawBody("refund-ok")
                .build());

        verifyNeverReleased();
        verifyNeverConfirmed();
    }

    private void assertPendingNotifyIgnored(String payStatus) {
        PayOrder order = pendingOrder();
        doReturn(order).when(service).queryByOutTradeNo("OT-1");
        doReturn(true).when(service).update(any());

        assertEquals(true, service.applyPayNotify(failNotifyWithStatus("OT-1:" + payStatus, payStatus)));

        verifyNeverReleased();
        verifyNeverConfirmed();
        verify(service, never()).update(any());
        verify(cache, never()).put(anyString(), eq("1"), anyLong());
    }

    private void verifyConfirmedOnce() {
        verify(quota).confirm(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
        verify(quota).confirm(eq("-1"), eq(PayQuotaDayService.MERCHANT), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
    }

    private void verifyReleasedOnce() {
        verify(quota).release(eq("-1"), eq(PayQuotaDayService.RULE), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
        verify(quota).release(eq("-1"), eq(PayQuotaDayService.MERCHANT), eq(1L),
                eq(new BigDecimal("10.00")), any(LocalDate.class));
    }

    private void verifyNeverConfirmed() {
        verify(quota, never()).confirm(any(), any(), any(), any());
        verify(quota, never()).confirm(any(), any(), any(), any(), any());
    }

    private void verifyNeverReleased() {
        verify(quota, never()).release(any(), any(), any(), any());
        verify(quota, never()).release(any(), any(), any(), any(), any());
    }

    private static PayCreateParam createParam() {
        PayCreateParam param = new PayCreateParam();
        param.setOutTradeNo("OT-1");
        param.setSubject("quota-test");
        param.setOrderAmount("10.00");
        param.setPayPlatform("WXPAY");
        param.setRouteRuleId(1L);
        param.setPayMerchantId(1L);
        return param;
    }

    private static PayOrder pendingOrder() {
        PayOrder order = new PayOrder();
        order.setId(1L);
        order.setTenantId("-1");
        order.setOutTradeNo("OT-1");
        order.setOrderAmount("10.00");
        order.setPayPlatform("WXPAY");
        order.setPayStatus(PayOrderPayStatusEnum.NO_TRADE.getValue());
        order.setRouteRuleId(1L);
        order.setPayMerchantId(1L);
        return order;
    }

    private static PayChannelNotifyResult successNotify() {
        return PayChannelNotifyResult.builder()
                .verified(true)
                .success(true)
                .outTradeNo("OT-1")
                .payAmount("10.00")
                .payStatus("SUCCESS")
                .tradeNo("TN-1")
                .notifyTimestamp(PayNotifySecurityUtils.nowEpochSeconds())
                .notifyEventId("OT-1:TN-1")
                .build();
    }

    private static PayChannelNotifyResult failNotify(String eventId) {
        return failNotifyWithStatus(eventId, "PAYERROR");
    }

    private static PayChannelNotifyResult failNotifyWithStatus(String eventId, String payStatus) {
        return PayChannelNotifyResult.builder()
                .verified(true)
                .success(false)
                .outTradeNo("OT-1")
                .payAmount("10.00")
                .payStatus(payStatus)
                .notifyTimestamp(PayNotifySecurityUtils.nowEpochSeconds())
                .notifyEventId(eventId)
                .build();
    }
}
