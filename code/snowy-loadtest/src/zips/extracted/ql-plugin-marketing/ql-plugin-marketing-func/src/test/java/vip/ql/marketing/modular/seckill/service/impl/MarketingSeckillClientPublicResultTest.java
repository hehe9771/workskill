package vip.ql.marketing.modular.seckill.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillProductClientResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillSkuClientResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillTimeSlotClientResult;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillActivityService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillProductService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillTimeSlotService;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MarketingSeckillClientPublicResultTest {

    private MarketingSeckillProductService productService;
    private MarketingSeckillActivityService activityService;
    private MarketingSeckillClientServiceImpl service;

    @BeforeEach
    void setUp() {
        productService = mock(MarketingSeckillProductService.class);
        activityService = mock(MarketingSeckillActivityService.class);
        service = new MarketingSeckillClientServiceImpl();
        ReflectionTestUtils.setField(service, "marketingSeckillProductService", productService);
        ReflectionTestUtils.setField(service, "marketingSeckillActivityService", activityService);
    }

    @Test
    void detailOnlyReturnsEnabledSkuAndNoInternalFields() {
        MarketingSeckillProduct product = product("ON");
        product.setTenantId("tenant-secret");
        product.setCostPrice(java.math.BigDecimal.ONE);
        product.setSkuList(List.of(sku(201L, "YES"), sku(202L, "NO")));
        when(productService.detail(any())).thenReturn(product);
        when(activityService.getById(101L)).thenReturn(activeActivity("ON"));

        MarketingSeckillProductClientResult result = service.productDetail(1L);

        assertEquals(List.of(201L), result.getSkuList().stream().map(MarketingSeckillSkuClientResult::getId).toList());
        assertFalse(hasField(MarketingSeckillProductClientResult.class, "costPrice"));
        assertFalse(hasField(MarketingSeckillProductClientResult.class, "tenantId"));
        assertFalse(hasField(MarketingSeckillProductClientResult.class, "createUser"));
        assertFalse(hasField(MarketingSeckillSkuClientResult.class, "shopSkuId"));
    }

    @Test
    void detailRejectsOffShelfProduct() {
        when(productService.detail(any())).thenReturn(product("OFF"));
        assertThrows(CommonException.class, () -> service.productDetail(1L));
    }

    @Test
    void detailRejectsInactiveOrExpiredActivity() {
        MarketingSeckillProduct product = product("ON");
        when(productService.detail(any())).thenReturn(product);
        when(activityService.getById(101L)).thenReturn(activeActivity("OFF"));
        assertThrows(CommonException.class, () -> service.productDetail(1L));

        MarketingSeckillActivity expired = activeActivity("ON");
        expired.setActivityStartDate(new Date(System.currentTimeMillis() - 20_000));
        expired.setActivityEndDate(new Date(System.currentTimeMillis() - 10_000));
        when(activityService.getById(101L)).thenReturn(expired);
        assertThrows(CommonException.class, () -> service.productDetail(1L));
    }

    @Test
    void timeSlotListReturnsPublicFieldsOnly() {
        MarketingSeckillTimeSlotService timeSlotService = mock(MarketingSeckillTimeSlotService.class);
        MarketingSeckillTimeSlot slot = new MarketingSeckillTimeSlot();
        slot.setId(901L);
        slot.setTenantId("tenant-secret");
        slot.setSlotName("上午场");
        slot.setStartTime("00:00:00");
        slot.setEndTime("23:59:59");
        slot.setStatus("ENABLED");
        slot.setSortCode(10);
        when(timeSlotService.listEnabled()).thenReturn(List.of(slot));
        ReflectionTestUtils.setField(service, "marketingSeckillTimeSlotService", timeSlotService);

        List<MarketingSeckillTimeSlotClientResult> result = service.timeSlotList();

        assertEquals(901L, result.get(0).getId());
        assertFalse(hasField(MarketingSeckillTimeSlotClientResult.class, "tenantId"));
        assertFalse(hasField(MarketingSeckillTimeSlotClientResult.class, "status"));
        assertFalse(hasField(MarketingSeckillTimeSlotClientResult.class, "sortCode"));
        assertFalse(hasField(MarketingSeckillTimeSlotClientResult.class, "createUser"));
    }

    private static MarketingSeckillProduct product(String listingStatus) {
        MarketingSeckillProduct product = new MarketingSeckillProduct();
        product.setId(1L);
        product.setActivityId(101L);
        product.setListingStatus(listingStatus);
        return product;
    }

    private static MarketingSeckillSku sku(Long id, String enabled) {
        MarketingSeckillSku sku = new MarketingSeckillSku();
        sku.setId(id);
        sku.setEnabled(enabled);
        return sku;
    }

    private static MarketingSeckillActivity activeActivity(String listingStatus) {
        MarketingSeckillActivity activity = new MarketingSeckillActivity();
        activity.setId(101L);
        activity.setListingStatus(listingStatus);
        activity.setActivityStartDate(new Date(System.currentTimeMillis() - 10_000));
        activity.setActivityEndDate(new Date(System.currentTimeMillis() + 10_000));
        return activity;
    }

    private static boolean hasField(Class<?> type, String fieldName) {
        try {
            type.getDeclaredField(fieldName);
            return true;
        } catch (NoSuchFieldException ignored) {
            return false;
        }
    }
}
