package vip.ql.marketing.modular.group.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.modular.group.entity.MarketingGroupActivity;
import vip.ql.marketing.modular.group.entity.MarketingGroupSku;
import vip.ql.marketing.modular.group.result.MarketingGroupActivityClientResult;
import vip.ql.marketing.modular.group.result.MarketingGroupSkuClientResult;
import vip.ql.marketing.modular.group.service.MarketingGroupActivityService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MarketingGroupClientPublicActivityTest {

    private MarketingGroupActivityService activityService;
    private MarketingGroupClientServiceImpl service;

    @BeforeEach
    void setUp() {
        activityService = mock(MarketingGroupActivityService.class);
        service = new MarketingGroupClientServiceImpl();
        ReflectionTestUtils.setField(service, "marketingGroupActivityService", activityService);
    }

    @Test
    void detailOnlyReturnsEnabledSkuAndNoInternalFields() {
        MarketingGroupActivity activity = activeActivity();
        activity.setTenantId("tenant-secret");
        activity.setVirtualFillNum(3);
        activity.setVirtualFillRate(80);
        activity.setSkuList(List.of(sku(201L, "YES"), sku(202L, "NO")));
        when(activityService.detail(any())).thenReturn(activity);

        MarketingGroupActivityClientResult result = service.activityDetail(101L);

        assertEquals("IN_PROGRESS", result.getActivityStatus());
        assertEquals(List.of(201L), result.getSkuList().stream().map(MarketingGroupSkuClientResult::getId).toList());
        assertFalse(hasField(MarketingGroupActivityClientResult.class, "virtualFillNum"));
        assertFalse(hasField(MarketingGroupActivityClientResult.class, "virtualFillRate"));
        assertFalse(hasField(MarketingGroupActivityClientResult.class, "tenantId"));
        assertFalse(hasField(MarketingGroupActivityClientResult.class, "createUser"));
        assertFalse(hasField(MarketingGroupSkuClientResult.class, "costPrice"));
        assertFalse(hasField(MarketingGroupSkuClientResult.class, "shopSkuId"));
    }

    @Test
    void detailRejectsOffShelfOrOutOfWindowActivity() {
        MarketingGroupActivity offShelf = activeActivity();
        offShelf.setListingStatus("OFF");
        when(activityService.detail(any())).thenReturn(offShelf);
        assertThrows(CommonException.class, () -> service.activityDetail(101L));

        MarketingGroupActivity future = activeActivity();
        future.setActivityStartTime(new Date(System.currentTimeMillis() + 10_000));
        future.setActivityEndTime(new Date(System.currentTimeMillis() + 20_000));
        when(activityService.detail(any())).thenReturn(future);
        assertThrows(CommonException.class, () -> service.activityDetail(101L));

        MarketingGroupActivity missingWindow = activeActivity();
        missingWindow.setActivityEndTime(null);
        when(activityService.detail(any())).thenReturn(missingWindow);
        assertThrows(CommonException.class, () -> service.activityDetail(101L));
    }

    private static MarketingGroupActivity activeActivity() {
        MarketingGroupActivity activity = new MarketingGroupActivity();
        activity.setId(101L);
        activity.setListingStatus("ON");
        activity.setActivityStartTime(new Date(System.currentTimeMillis() - 10_000));
        activity.setActivityEndTime(new Date(System.currentTimeMillis() + 10_000));
        return activity;
    }

    private static MarketingGroupSku sku(Long id, String enabled) {
        MarketingGroupSku sku = new MarketingGroupSku();
        sku.setId(id);
        sku.setEnabled(enabled);
        sku.setGroupPrice(BigDecimal.TEN);
        return sku;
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
