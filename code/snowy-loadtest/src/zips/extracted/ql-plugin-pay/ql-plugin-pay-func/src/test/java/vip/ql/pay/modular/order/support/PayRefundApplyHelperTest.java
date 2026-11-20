/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.support;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.pay.api.event.PayRefundSuccessEvent;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderRefund;
import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;
import vip.ql.pay.modular.order.mapper.PayOrderRefundMapper;
import vip.ql.pay.modular.order.service.PayOrderRefundService;
import vip.ql.pay.modular.order.service.impl.PayOrderRefundServiceImpl;
import vip.ql.pay.modular.order.service.impl.PayOrderServiceImpl;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayRefundApplyHelperTest {

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                PayOrderRefund.class);
    }

    @Test
    void savesPendingBeforeInvokingChannelThenUpdatesSuccess() throws Exception {
        PayOrderRefundService refundService = mock(PayOrderRefundService.class);
        PayRefundApplyHelper.ChannelRefundInvoker invoker =
                mock(PayRefundApplyHelper.ChannelRefundInvoker.class);
        PayRefundApplyHelper helper = helper(refundService);
        PayOrder order = order();
        PayRefundApplyHelper.ChannelRefundResult result =
                new PayRefundApplyHelper.ChannelRefundResult();
        result.tradeNo = "channel-refund-1";
        result.reqRaw = "actual-channel-request";
        result.respRaw = "success-response";
        result.success = true;
        doReturn(result).when(invoker).invoke(anyString(), anyString(), any());

        helper.refund(order, "12.34", invoker);

        InOrder sequence = inOrder(refundService, invoker);
        sequence.verify(refundService).insertPending(eq(order), anyString(), eq("12.34"), anyString());
        sequence.verify(invoker).invoke(anyString(), anyString(), any());
        sequence.verify(refundService).updateRequestRaw(anyString(), eq("actual-channel-request"));
        sequence.verify(refundService).updateChannelResult(anyString(), eq("channel-refund-1"),
                eq("success-response"), eq(PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue()), any(Date.class));
    }

    @Test
    void channelExceptionMarksApplicationFailedAndRethrows() throws Exception {
        PayOrderRefundService refundService = mock(PayOrderRefundService.class);
        PayRefundApplyHelper.ChannelRefundInvoker invoker =
                mock(PayRefundApplyHelper.ChannelRefundInvoker.class);
        PayRefundApplyHelper helper = helper(refundService);
        IllegalStateException failure = new IllegalStateException("channel unavailable");
        doThrow(failure).when(invoker).invoke(anyString(), anyString(), any());

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> helper.refund(order(), "8.88", invoker));

        assertSame(failure, thrown);
        verify(refundService).updateChannelResult(anyString(), eq(null),
                eq("java.lang.IllegalStateException: channel unavailable"),
                eq(PayOrderRefundStatusEnum.REFUND_FAIL.getValue()), any(Date.class));
    }

    @Test
    void channelExceptionAfterPersistReqKeepsRealRequestRaw() throws Exception {
        PayOrderRefundService refundService = mock(PayOrderRefundService.class);
        PayRefundApplyHelper.ChannelRefundInvoker invoker =
                mock(PayRefundApplyHelper.ChannelRefundInvoker.class);
        PayRefundApplyHelper helper = helper(refundService);
        IllegalStateException failure = new IllegalStateException("channel unavailable");
        doAnswer(invocation -> {
            invocation.getArgument(2, java.util.function.Consumer.class).accept("REAL");
            throw failure;
        }).when(invoker).invoke(anyString(), anyString(), any());

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> helper.refund(order(), "8.88", invoker));

        assertSame(failure, thrown);
        InOrder sequence = inOrder(refundService, invoker);
        sequence.verify(refundService).insertPending(any(), anyString(), eq("8.88"), anyString());
        sequence.verify(invoker).invoke(anyString(), anyString(), any());
        sequence.verify(refundService).updateRequestRaw(anyString(), eq("REAL"));
        sequence.verify(refundService).updateChannelResult(anyString(), eq(null),
                eq("java.lang.IllegalStateException: channel unavailable"),
                eq(PayOrderRefundStatusEnum.REFUND_FAIL.getValue()), any(Date.class));
    }

    @Test
    void successfulChannelResponsePersistFailureIsNotMarkedFailed() throws Exception {
        PayOrderRefundService refundService = mock(PayOrderRefundService.class);
        PayRefundApplyHelper.ChannelRefundInvoker invoker =
                mock(PayRefundApplyHelper.ChannelRefundInvoker.class);
        PayRefundApplyHelper helper = helper(refundService);
        PayRefundApplyHelper.ChannelRefundResult result =
                new PayRefundApplyHelper.ChannelRefundResult();
        result.tradeNo = "channel-refund-1";
        result.respRaw = "success-response";
        result.success = true;
        IllegalStateException persistFailure = new IllegalStateException("database unavailable");
        doReturn(result).when(invoker).invoke(anyString(), anyString(), any());
        doThrow(persistFailure).when(refundService).updateChannelResult(anyString(),
                eq("channel-refund-1"), eq("success-response"),
                eq(PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue()), any(Date.class));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> helper.refund(order(), "12.34", invoker));

        assertSame(persistFailure, thrown);
        verify(refundService, times(1)).updateChannelResult(anyString(), any(), anyString(),
                anyString(), any(Date.class));
        verify(refundService, never()).updateChannelResult(anyString(), eq(null), anyString(),
                eq(PayOrderRefundStatusEnum.REFUND_FAIL.getValue()), any(Date.class));
    }

    @Test
    void refundNotifyPublishesSuccessOnlyAfterPendingCas() {
        PayOrderRefundMapper mapper = mock(PayOrderRefundMapper.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        PayOrderRefundServiceImpl service = refundService(mapper, publisher);
        PayOrderRefund refund = refund();
        when(mapper.update(eq(null), any())).thenAnswer(invocation -> {
            AbstractWrapper<?, ?, ?> update = invocation.getArgument(1);
            update.getSqlSegment();
            return update.getParamNameValuePairs().containsValue(
                    PayOrderRefundStatusEnum.REFUND_PENDING.getValue()) ? 1 : 0;
        });
        when(mapper.selectOne(any(), eq(true))).thenReturn(refund);

        service.updateRefundNotify(refund.getRefundNo(), "notify",
                PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue(), new Date());

        verify(publisher).publishEvent(any(PayRefundSuccessEvent.class));
    }

    @Test
    void updateChannelResultDoesNotPublishWhenPendingCasMisses() {
        PayOrderRefundMapper mapper = mock(PayOrderRefundMapper.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        PayOrderRefundServiceImpl service = refundService(mapper, publisher);
        when(mapper.update(eq(null), any())).thenReturn(0);
        when(mapper.selectOne(any(), eq(true))).thenReturn(refund());

        service.updateChannelResult("refund-1", "trade-1", "response",
                PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue(), new Date());

        verify(publisher, never()).publishEvent(any(PayRefundSuccessEvent.class));
    }

    @Test
    void updateRefundInfoDoesNotPublishWhenPendingCasMisses() {
        PayOrderRefundMapper mapper = mock(PayOrderRefundMapper.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        PayOrderRefundServiceImpl service = refundService(mapper, publisher);
        when(mapper.update(eq(null), any())).thenReturn(0);
        when(mapper.selectOne(any(), eq(true))).thenReturn(refund());

        service.updateRefundInfo("refund-1",
                PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue(), new Date());

        verify(publisher, never()).publishEvent(any(PayRefundSuccessEvent.class));
    }

    @Test
    void refundNotifyWithoutPendingApplicationDoesNotInsertRefundRow() {
        PayOrderRefundService refundService = mock(PayOrderRefundService.class);
        PayOrderServiceImpl orderService = spy(new PayOrderServiceImpl());
        ReflectionTestUtils.setField(orderService, "payOrderRefundService", refundService);
        PayOrder order = order();
        doReturn(order).when(orderService).queryByOutTradeNo("order-1");
        doReturn(true).when(orderService).updateById(order);
        when(refundService.findLatestPendingByOutTradeNo("order-1")).thenReturn(null);
        PayChannelNotifyResult result = PayChannelNotifyResult.builder()
                .outTradeNo("order-1")
                .verified(true)
                .success(true)
                .rawBody("refund-notify")
                .build();

        assertTrue(orderService.applyRefundNotify(result));

        verify(refundService, never()).save(any());
        verify(refundService, never()).updateRefundNotify(anyString(), anyString(), anyString(), any(Date.class));
    }

    @Test
    void refundNotifyMatchesExactRefundNumberBeforeOrderFallback() {
        PayOrderRefundService refundService = mock(PayOrderRefundService.class);
        PayOrderServiceImpl orderService = spy(new PayOrderServiceImpl());
        ReflectionTestUtils.setField(orderService, "payOrderRefundService", refundService);
        PayOrder order = order();
        PayOrderRefund exact = refund();
        doReturn(order).when(orderService).queryByOutTradeNo("order-1");
        doReturn(true).when(orderService).updateById(order);
        when(refundService.findByRefundNo("refund-1")).thenReturn(exact);
        PayChannelNotifyResult result = PayChannelNotifyResult.builder()
                .outTradeNo("order-1")
                .refundNo("refund-1")
                .verified(true)
                .success(true)
                .rawBody("exact-refund-notify")
                .build();

        assertTrue(orderService.applyRefundNotify(result));

        verify(refundService).findByRefundNo("refund-1");
        verify(refundService, never()).findLatestPendingByOutTradeNo(anyString());
        verify(refundService).updateRefundNotify(eq("refund-1"), eq("exact-refund-notify"),
                eq(PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue()), any(Date.class));
    }

    private static PayRefundApplyHelper helper(PayOrderRefundService refundService) {
        PayRefundApplyHelper helper = new PayRefundApplyHelper();
        ReflectionTestUtils.setField(helper, "payOrderRefundService", refundService);
        return helper;
    }

    private static PayOrderRefundServiceImpl refundService(PayOrderRefundMapper mapper,
                                                           ApplicationEventPublisher publisher) {
        PayOrderRefundServiceImpl service = new PayOrderRefundServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "eventPublisher", publisher);
        return service;
    }

    private static PayOrderRefund refund() {
        PayOrderRefund refund = new PayOrderRefund();
        refund.setOutTradeNo("order-1");
        refund.setRefundNo("refund-1");
        refund.setRefundAmount("12.34");
        return refund;
    }

    private static PayOrder order() {
        PayOrder order = new PayOrder();
        order.setId(9001L);
        order.setTenantId("-1");
        order.setOutTradeNo("order-1");
        order.setPayUserId("buyer-1");
        return order;
    }
}
