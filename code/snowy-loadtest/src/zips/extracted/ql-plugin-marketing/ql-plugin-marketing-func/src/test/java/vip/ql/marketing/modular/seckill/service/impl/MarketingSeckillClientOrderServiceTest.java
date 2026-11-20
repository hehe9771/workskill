/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillClientCreateOrderParam;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillActivityService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillOrderService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillProductService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillSkuService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillTimeSlotService;
import vip.ql.order.api.OrderApi;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingSeckillClientOrderServiceTest {

    private MarketingSeckillTimeSlotService timeSlotService;
    private OrderApi orderApi;
    private MarketingSeckillClientServiceImpl service;

    @BeforeEach
    void setUp() {
        MarketingSeckillProductService productService = mock(MarketingSeckillProductService.class);
        MarketingSeckillSkuService skuService = mock(MarketingSeckillSkuService.class);
        MarketingSeckillActivityService activityService = mock(MarketingSeckillActivityService.class);
        MarketingSeckillOrderService orderService = mock(MarketingSeckillOrderService.class);
        timeSlotService = mock(MarketingSeckillTimeSlotService.class);
        orderApi = mock(OrderApi.class);
        service = new MarketingSeckillClientServiceImpl();
        ReflectionTestUtils.setField(service, "marketingSeckillProductService", productService);
        ReflectionTestUtils.setField(service, "marketingSeckillSkuService", skuService);
        ReflectionTestUtils.setField(service, "marketingSeckillActivityService", activityService);
        ReflectionTestUtils.setField(service, "marketingSeckillOrderService", orderService);
        ReflectionTestUtils.setField(service, "marketingSeckillTimeSlotService", timeSlotService);
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
        ReflectionTestUtils.setField(service, "clock",
                Clock.fixed(Instant.parse("2026-07-30T03:30:00Z"), ZoneId.of("Asia/Shanghai")));
        when(productService.getById(301L)).thenReturn(product());
        when(skuService.getById(201L)).thenReturn(sku());
        when(activityService.getById(101L)).thenReturn(activity());
    }

    @Test
    void omittedSlotResolvesCurrentEnabledBoundSlot() {
        when(timeSlotService.listEnabled()).thenReturn(List.of(slot(911L, "11:00:00", "13:00:00")));
        MarketingSeckillClientCreateOrderParam param = orderParam(null);

        service.previewOrder(1001L, param);

        assertEquals(911L, param.getTimeSlotId());
        verify(orderApi).clientPreview(any(), any());
    }

    @Test
    void forgedSlotIsRejectedWhenItIsNotAProductBoundActiveSlot() {
        when(timeSlotService.listEnabled()).thenReturn(List.of(slot(911L, "11:00:00", "13:00:00")));

        assertThrows(CommonException.class, () -> service.previewOrder(1001L, orderParam(912L)));
    }

    @Test
    void expiredOrNotStartedBoundSlotsAreRejected() {
        when(timeSlotService.listEnabled()).thenReturn(List.of(slot(913L, "09:00:00", "10:00:00")));
        assertThrows(CommonException.class, () -> service.previewOrder(1001L, orderParam(null)));

        when(timeSlotService.listEnabled()).thenReturn(List.of(slot(914L, "13:00:00", "15:00:00")));
        assertThrows(CommonException.class, () -> service.previewOrder(1001L, orderParam(null)));
    }

    @Test
    void activeBoundSlotIsAcceptedUsingShanghaiClock() {
        when(timeSlotService.listEnabled()).thenReturn(List.of(slot(911L, "11:00:00", "13:00:00")));

        service.previewOrder(1001L, orderParam(911L));

        verify(orderApi).clientPreview(any(), any());
    }

    private static MarketingSeckillClientCreateOrderParam orderParam(Long timeSlotId) {
        MarketingSeckillClientCreateOrderParam param = new MarketingSeckillClientCreateOrderParam();
        param.setAddressId(1L);
        param.setSeckillProductId(301L);
        param.setSeckillSkuId(201L);
        param.setQuantity(1);
        param.setTimeSlotId(timeSlotId);
        return param;
    }

    private static MarketingSeckillProduct product() {
        MarketingSeckillProduct product = new MarketingSeckillProduct();
        product.setId(301L);
        product.setActivityId(101L);
        product.setListingStatus("ON");
        // KEEP: timeSlotIds is CSV of Long IDs (911=active window, 913=expired, 914=upcoming)
        product.setTimeSlotIds("911,913,914");
        return product;
    }

    private static MarketingSeckillSku sku() {
        MarketingSeckillSku sku = new MarketingSeckillSku();
        sku.setId(201L);
        sku.setSeckillProductId(301L);
        sku.setShopSkuId(401L);
        sku.setEnabled("YES");
        sku.setSeckillPrice(BigDecimal.TEN);
        sku.setStock(10);
        return sku;
    }

    private static MarketingSeckillActivity activity() {
        MarketingSeckillActivity activity = new MarketingSeckillActivity();
        activity.setId(101L);
        activity.setListingStatus("ON");
        activity.setActivityStartDate(Date.from(Instant.parse("2026-07-30T00:00:00Z")));
        activity.setActivityEndDate(Date.from(Instant.parse("2026-07-30T16:00:00Z")));
        return activity;
    }

    private static MarketingSeckillTimeSlot slot(Long id, String start, String end) {
        MarketingSeckillTimeSlot slot = new MarketingSeckillTimeSlot();
        slot.setId(id);
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setStatus("ENABLED");
        return slot;
    }
}
