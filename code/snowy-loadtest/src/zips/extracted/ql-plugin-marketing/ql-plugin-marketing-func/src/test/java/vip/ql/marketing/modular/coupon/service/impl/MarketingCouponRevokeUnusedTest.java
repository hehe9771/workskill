package vip.ql.marketing.modular.coupon.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;
import vip.ql.marketing.modular.coupon.service.MarketingCouponUserService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingCouponRevokeUnusedTest {

    private MarketingCouponServiceImpl service;
    private MarketingCouponUserService marketingCouponUserService;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), MarketingCoupon.class);
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), MarketingCouponUser.class);
        service = new MarketingCouponServiceImpl();
        marketingCouponUserService = mock(MarketingCouponUserService.class);
        ReflectionTestUtils.setField(service, "marketingCouponUserService", marketingCouponUserService);
    }

    @Test
    void revokeMoreThanUnusedThrowsMaxDeduct() {
        when(marketingCouponUserService.count(any())).thenReturn(2L);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.revokeUnused(1001L, 10L, 3));
        assertEquals("最多可减少 2", ex.getMessage());
    }

    @Test
    void revokeUnusedMarksRowsInvalid() {
        when(marketingCouponUserService.count(any())).thenReturn(2L);
        MarketingCouponUser a = unused(1L);
        MarketingCouponUser b = unused(2L);
        when(marketingCouponUserService.list(any(Wrapper.class))).thenReturn(List.of(a, b));

        service.revokeUnused(1001L, 10L, 2);

        ArgumentCaptor<MarketingCouponUser> captor = ArgumentCaptor.forClass(MarketingCouponUser.class);
        verify(marketingCouponUserService, times(2)).updateById(captor.capture());
        List<MarketingCouponUser> updated = captor.getAllValues();
        assertEquals(2, updated.size());
        assertEquals("INVALID", updated.get(0).getUseStatus());
        assertEquals("INVALID", updated.get(1).getUseStatus());
        assertEquals("INVALID", a.getUseStatus());
        assertEquals("INVALID", b.getUseStatus());
    }

    @Test
    void countUnusedReturnsUnusedRows() {
        when(marketingCouponUserService.count(any())).thenReturn(2L);
        assertEquals(2, service.countUnused(1001L, 10L));
    }

    private static MarketingCouponUser unused(Long id) {
        MarketingCouponUser row = new MarketingCouponUser();
        row.setId(id);
        row.setUserId(1001L);
        row.setCouponId(10L);
        row.setUseStatus("UNUSED");
        return row;
    }
}
