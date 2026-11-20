/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;
import vip.ql.marketing.modular.seckill.enums.MarketingSeckillHomeZoneStatusEnum;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillHomeZoneParam;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillHomeZoneResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillProductClientResult;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillActivityService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillProductService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillTimeSlotService;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingSeckillHomeZoneServiceTest {

    /** Running recommended activity (formerly label "running"). */
    private static final Long RUNNING_ID = 901L;
    /** Upcoming activity id (formerly label "upcoming"). */
    private static final Long UPCOMING_ID = 914L;
    /** Exhausted running activity with only past slots. */
    private static final Long EXHAUSTED_ID = 902L;
    private static final Long EARLIER_ID = 903L;
    private static final Long LATER_ID = 904L;
    private static final Long MISSING_ID = 999L;
    /** Active clock window 11:00-13:00 (formerly "s1"). */
    private static final Long SLOT_S1 = 201L;
    /** Upcoming clock window 13:00-15:00 (formerly "s2"). */
    private static final Long SLOT_S2 = 202L;
    /** Expired clock window 09:00-10:00. */
    private static final Long SLOT_EXPIRED = 913L;
    /** Next upcoming slot after expired (formerly "next"). */
    private static final Long SLOT_NEXT = 203L;
    /** Unrelated global slot (formerly "global"). */
    private static final Long SLOT_GLOBAL = 990L;
    private static final Long PRODUCT_P1 = 301L;
    private static final Long PRODUCT_P2 = 302L;
    private static final Long PRODUCT_P3 = 303L;

    private MarketingSeckillActivityService activityService;
    private MarketingSeckillTimeSlotService timeSlotService;
    private MarketingSeckillProductService productService;
    private MarketingSeckillClientServiceImpl service;

    @BeforeEach
    void setUp() {
        activityService = mock(MarketingSeckillActivityService.class);
        timeSlotService = mock(MarketingSeckillTimeSlotService.class);
        productService = mock(MarketingSeckillProductService.class);
        service = new MarketingSeckillClientServiceImpl();
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MarketingSeckillProduct.class);
        ReflectionTestUtils.setField(service, "marketingSeckillActivityService", activityService);
        ReflectionTestUtils.setField(service, "marketingSeckillTimeSlotService", timeSlotService);
        ReflectionTestUtils.setField(service, "marketingSeckillProductService", productService);
        ReflectionTestUtils.setField(service, "clock",
                Clock.fixed(Instant.parse("2026-07-30T03:30:00Z"), ZoneId.of("Asia/Shanghai")));
    }

    @Test
    void autoModePrefersRunningRecommendedActivity() {
        Instant now = Instant.parse("2026-07-30T03:30:00Z");
        ReflectionTestUtils.setField(service, "clock",
                Clock.fixed(now, ZoneId.of("Asia/Shanghai")));
        MarketingSeckillActivity running = runningActivity();
        running.setTimeSlotIds(String.valueOf(SLOT_S1));
        when(activityService.list(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(upcomingActivity(), running));
        when(timeSlotService.listEnabled()).thenReturn(List.of(slot(SLOT_S1, "11:00:00", "13:00:00")));
        when(productService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(product(PRODUCT_P1)));

        MarketingSeckillHomeZoneResult result = service.homeZone(autoParam(4));

        assertEquals(MarketingSeckillHomeZoneStatusEnum.RUNNING, result.getStatus());
        assertEquals(RUNNING_ID, result.getActivityId());
        assertEquals("2026-07-30T11:30:00+08:00", result.getServerTime());
        assertEquals(List.of(PRODUCT_P1), result.getProducts().stream().map(
                MarketingSeckillProductClientResult::getId).toList());
    }

    @Test
    void autoModeFallsBackWhenFirstRunningActivityHasNoRemainingSlot() {
        MarketingSeckillActivity exhausted = runningActivity();
        exhausted.setId(EXHAUSTED_ID);
        exhausted.setSortCode(1);
        exhausted.setTimeSlotIds(String.valueOf(SLOT_EXPIRED));
        MarketingSeckillActivity upcoming = runningActivity();
        upcoming.setId(UPCOMING_ID);
        upcoming.setSortCode(2);
        upcoming.setTimeSlotIds(String.valueOf(SLOT_NEXT));
        when(activityService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(exhausted, upcoming));
        when(timeSlotService.listEnabled()).thenReturn(List.of(
                slot(SLOT_EXPIRED, "09:00:00", "10:00:00"),
                slot(SLOT_NEXT, "13:00:00", "15:00:00")));
        when(productService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(product(PRODUCT_P1)));

        MarketingSeckillHomeZoneResult result = service.homeZone(autoParam(4));

        assertEquals(UPCOMING_ID, result.getActivityId());
        assertEquals(SLOT_NEXT, result.getTimeSlotId());
        assertEquals(MarketingSeckillHomeZoneStatusEnum.UPCOMING, result.getStatus());
    }

    @Test
    void fixedModeDoesNotFallBackToAnotherActivity() {
        when(activityService.getById(MISSING_ID)).thenReturn(null);

        assertEquals(MarketingSeckillHomeZoneStatusEnum.EMPTY,
                service.homeZone(fixedParam(MISSING_ID, null, 4)).getStatus());
        verify(activityService, never()).list(any(LambdaQueryWrapper.class));
    }

    @Test
    void returnsUpcomingWithStartCountdownTarget() {
        MarketingSeckillActivity running = runningActivity();
        running.setTimeSlotIds(String.valueOf(SLOT_S2));
        when(activityService.list(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(running));
        when(timeSlotService.listEnabled())
                .thenReturn(List.of(slot(SLOT_S2, "13:00:00", "15:00:00")));
        when(productService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(product(PRODUCT_P1)));

        MarketingSeckillHomeZoneResult result = service.homeZone(autoParam(4));

        assertEquals(MarketingSeckillHomeZoneStatusEnum.UPCOMING, result.getStatus());
        assertEquals(SLOT_S2, result.getTimeSlotId());
        assertEquals("2026-07-30T13:00:00+08:00", result.getStartAt());
    }

    @Test
    void respectsConfiguredProductOrderAndLimit() {
        MarketingSeckillActivity running = runningActivity();
        running.setTimeSlotIds(String.valueOf(SLOT_S1));
        when(activityService.getById(RUNNING_ID)).thenReturn(running);
        when(timeSlotService.listEnabled())
                .thenReturn(List.of(slot(SLOT_S1, "11:00:00", "13:00:00")));
        when(productService.list(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(product(PRODUCT_P1), product(PRODUCT_P2), product(PRODUCT_P3)));
        MarketingSeckillHomeZoneParam param = fixedParam(RUNNING_ID, SLOT_S1, 2);
        param.setProductIds(PRODUCT_P2 + "," + PRODUCT_P1 + "," + PRODUCT_P3);

        MarketingSeckillHomeZoneResult result = service.homeZone(param);

        assertEquals(List.of(PRODUCT_P2, PRODUCT_P1), result.getProducts().stream()
                .map(MarketingSeckillProductClientResult::getId).toList());
    }

    @Test
    void returnsEmptyWhenNoValidProducts() {
        MarketingSeckillActivity running = runningActivity();
        running.setTimeSlotIds(String.valueOf(SLOT_S1));
        when(activityService.getById(RUNNING_ID)).thenReturn(running);
        when(timeSlotService.listEnabled())
                .thenReturn(List.of(slot(SLOT_S1, "11:00:00", "13:00:00")));
        when(productService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        assertEquals(MarketingSeckillHomeZoneStatusEnum.EMPTY,
                service.homeZone(fixedParam(RUNNING_ID, SLOT_S1, 4)).getStatus());
    }

    @Test
    void fixedModeMovesOnlyToNextSlotInSameActivity() {
        MarketingSeckillActivity running = runningActivity();
        running.setTimeSlotIds(SLOT_EXPIRED + "," + SLOT_NEXT);
        when(activityService.getById(RUNNING_ID)).thenReturn(running);
        when(timeSlotService.listEnabled()).thenReturn(List.of(
                slot(SLOT_EXPIRED, "09:00:00", "10:00:00"),
                slot(SLOT_NEXT, "13:00:00", "15:00:00")));
        when(productService.list(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(product(PRODUCT_P1)));

        MarketingSeckillHomeZoneResult result =
                service.homeZone(fixedParam(RUNNING_ID, null, 4));

        assertEquals(RUNNING_ID, result.getActivityId());
        assertEquals(SLOT_NEXT, result.getTimeSlotId());
        assertEquals(MarketingSeckillHomeZoneStatusEnum.UPCOMING, result.getStatus());
    }

    @Test
    void unboundActivityUsesItsOwnWindowDespiteEnabledGlobalSlots() {
        when(activityService.getById(RUNNING_ID)).thenReturn(runningActivity());
        when(timeSlotService.listEnabled()).thenReturn(List.of(slot(SLOT_GLOBAL, "11:00:00", "13:00:00")));
        when(productService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(product(PRODUCT_P1)));

        MarketingSeckillHomeZoneResult result = service.homeZone(fixedParam(RUNNING_ID, null, 4));

        assertNull(result.getTimeSlotId());
        assertEquals("2026-07-30T08:00:00+08:00", result.getStartAt());
        assertEquals("2026-07-31T00:00:00+08:00", result.getEndAt());
        assertEquals(List.of(PRODUCT_P1), result.getProducts().stream()
                .map(MarketingSeckillProductClientResult::getId).toList());
        ArgumentCaptor<LambdaQueryWrapper<MarketingSeckillProduct>> wrapperCaptor = wrapperCaptor();
        verify(productService).list(wrapperCaptor.capture());
        assertFalse(wrapperCaptor.getValue().getSqlSegment().contains("time_slot_ids"));
    }

    @Test
    void unboundActivityRejectsSpecifiedTimeSlot() {
        when(activityService.getById(RUNNING_ID)).thenReturn(runningActivity());

        MarketingSeckillHomeZoneResult result = service.homeZone(fixedParam(RUNNING_ID, SLOT_GLOBAL, 4));

        assertEquals(MarketingSeckillHomeZoneStatusEnum.EMPTY, result.getStatus());
        verify(productService, never()).list(any(LambdaQueryWrapper.class));
    }

    @Test
    void autoModeUsesNearestUpcomingBeforeSortCode() {
        MarketingSeckillActivity earlier = upcomingActivity();
        earlier.setId(EARLIER_ID);
        earlier.setSortCode(100);
        MarketingSeckillActivity later = upcomingActivity();
        later.setId(LATER_ID);
        later.setSortCode(1);
        later.setActivityStartDate(Date.from(Instant.parse("2026-07-30T08:00:00Z")));
        when(activityService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(later, earlier));
        when(timeSlotService.listEnabled()).thenReturn(List.of());
        when(productService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(product(PRODUCT_P1)));

        MarketingSeckillHomeZoneResult result = service.homeZone(autoParam(4));

        assertEquals(EARLIER_ID, result.getActivityId());
        assertEquals(MarketingSeckillHomeZoneStatusEnum.UPCOMING, result.getStatus());
    }

    @Test
    void defaultProductOrderUsesIdAsFinalStableKey() {
        when(activityService.getById(RUNNING_ID)).thenReturn(runningActivity());
        when(timeSlotService.listEnabled()).thenReturn(List.of());
        when(productService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(product(PRODUCT_P1)));

        service.homeZone(fixedParam(RUNNING_ID, null, 4));

        ArgumentCaptor<LambdaQueryWrapper<MarketingSeckillProduct>> wrapperCaptor = wrapperCaptor();
        verify(productService).list(wrapperCaptor.capture());
        assertTrue(wrapperCaptor.getValue().getSqlSegment().contains("id ASC"));
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<LambdaQueryWrapper<MarketingSeckillProduct>> wrapperCaptor() {
        return ArgumentCaptor.forClass(LambdaQueryWrapper.class);
    }

    private MarketingSeckillHomeZoneParam autoParam(int limit) {
        MarketingSeckillHomeZoneParam param = new MarketingSeckillHomeZoneParam();
        param.setMode("auto");
        param.setLimit(limit);
        return param;
    }

    private MarketingSeckillHomeZoneParam fixedParam(Long activityId, Long timeSlotId, int limit) {
        MarketingSeckillHomeZoneParam param = new MarketingSeckillHomeZoneParam();
        param.setMode("fixed");
        param.setActivityId(activityId);
        param.setTimeSlotId(timeSlotId);
        param.setLimit(limit);
        return param;
    }

    private MarketingSeckillActivity runningActivity() {
        MarketingSeckillActivity activity = new MarketingSeckillActivity();
        activity.setId(RUNNING_ID);
        activity.setActivityName("当前活动");
        activity.setListingStatus("ON");
        activity.setIsRecommend("YES");
        activity.setActivityStartDate(Date.from(Instant.parse("2026-07-30T00:00:00Z")));
        activity.setActivityEndDate(Date.from(Instant.parse("2026-07-30T16:00:00Z")));
        return activity;
    }

    private MarketingSeckillActivity upcomingActivity() {
        MarketingSeckillActivity activity = runningActivity();
        activity.setId(UPCOMING_ID);
        activity.setActivityStartDate(Date.from(Instant.parse("2026-07-30T06:00:00Z")));
        return activity;
    }

    private MarketingSeckillTimeSlot slot(Long id, String start, String end) {
        MarketingSeckillTimeSlot slot = new MarketingSeckillTimeSlot();
        slot.setId(id);
        slot.setSlotName(String.valueOf(id));
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setStatus("ENABLED");
        return slot;
    }

    private MarketingSeckillProduct product(Long id) {
        MarketingSeckillProduct product = new MarketingSeckillProduct();
        product.setId(id);
        product.setActivityId(RUNNING_ID);
        product.setListingStatus("ON");
        product.setSeckillTitle(String.valueOf(id));
        return product;
    }
}
