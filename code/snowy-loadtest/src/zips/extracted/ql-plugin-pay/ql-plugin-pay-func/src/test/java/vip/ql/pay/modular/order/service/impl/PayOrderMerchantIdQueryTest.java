package vip.ql.pay.modular.order.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.mapper.PayMerchantMapper;
import vip.ql.pay.modular.order.entity.PayOrder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayOrderMerchantIdQueryTest {

    private PayMerchantMapper merchantMapper;
    private PayOrderServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), PayOrder.class);
    }

    @BeforeEach
    void setUp() {
        merchantMapper = mock(PayMerchantMapper.class);
        service = spy(new PayOrderServiceImpl());
        ReflectionTestUtils.setField(service, "payMerchantMapper", merchantMapper);
    }

    @Test
    void mapPaidMerchantIds_usesChannelMerchantNo() {
        PayOrder paid = order("NO-1", "SUCCESS", "N", "MCH001", 11L);
        PayOrder unpaid = order("NO-2", "NO_TRADE", "N", "MCH002", 12L);
        doReturn(List.of(paid, unpaid)).when(service).list(any(Wrapper.class));

        Map<String, String> result = service.mapPaidMerchantIds(List.of("NO-1", "NO-2", " "));

        assertEquals("MCH001", result.get("NO-1"));
        assertTrue(!result.containsKey("NO-2"));
        verify(merchantMapper, never()).selectBatchIds(anyCollection());
    }

    @Test
    void mapPaidMerchantIds_fallsBackToMerchantRecord() {
        PayOrder refunded = order("NO-3", "SUCCESS", "Y", " ", 21L);
        doReturn(List.of(refunded)).when(service).list(any(Wrapper.class));
        PayMerchant merchant = new PayMerchant();
        merchant.setId(21L);
        merchant.setMchId("MCH-FALLBACK");
        when(merchantMapper.selectBatchIds(anyCollection())).thenReturn(List.of(merchant));

        Map<String, String> result = service.mapPaidMerchantIds(List.of("NO-3"));

        assertEquals("MCH-FALLBACK", result.get("NO-3"));
    }

    @Test
    void mapPaidMerchantIds_emptyInput() {
        assertTrue(service.mapPaidMerchantIds(List.of()).isEmpty());
        verify(service, never()).list(any(Wrapper.class));
    }

    private static PayOrder order(String outTradeNo, String payStatus, String hasRefund, String merchantId, Long payMerchantId) {
        PayOrder order = new PayOrder();
        order.setOutTradeNo(outTradeNo);
        order.setPayStatus(payStatus);
        order.setHasRefund(hasRefund);
        order.setMerchantId(merchantId);
        order.setPayMerchantId(payMerchantId);
        return order;
    }
}
