package vip.ql.marketing.modular.coupon.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;
import vip.ql.marketing.modular.coupon.mapper.MarketingCouponUserMapper;
import vip.ql.marketing.modular.coupon.service.MarketingCouponUserService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingCouponGrantForAdjustTest {

    private MarketingCouponServiceImpl service;
    private MarketingCouponUserService marketingCouponUserService;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), MarketingCoupon.class);
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), MarketingCouponUser.class);
        service = spy(new MarketingCouponServiceImpl());
        marketingCouponUserService = mock(MarketingCouponUserService.class);
        MarketingCouponUserMapper marketingCouponUserMapper = mock(MarketingCouponUserMapper.class);
        ReflectionTestUtils.setField(service, "marketingCouponUserService", marketingCouponUserService);
        ReflectionTestUtils.setField(service, "marketingCouponUserMapper", marketingCouponUserMapper);
        MemberProfileApi memberProfileApi = mock(MemberProfileApi.class);
        ReflectionTestUtils.setField(service, "memberProfileApi", memberProfileApi);
        MemberProfileSnapshot snapshot = new MemberProfileSnapshot();
        snapshot.setUserId(1001L);
        snapshot.setName("u1");
        when(memberProfileApi.getSnapshot(1001L)).thenReturn(snapshot);

        MarketingCoupon coupon = limitedCoupon();
        doReturn(coupon).when(service).queryEntity(10L);
        doReturn(true).when(service).updateById(any(MarketingCoupon.class));

        when(marketingCouponUserService.count(any())).thenReturn(1L);
    }

    @Test
    void grantForAdjustCreatesTwoUnusedWhenUserAlreadyHasUnused() {
        assertDoesNotThrow(() -> service.grantForAdjust(1001L, 10L, 2));

        List<MarketingCouponUser> saved = capturedSaves();
        assertEquals(2, saved.size());
        for (MarketingCouponUser row : saved) {
            assertEquals(1001L, row.getUserId());
            assertEquals(10L, row.getCouponId());
            assertEquals("UNUSED", row.getUseStatus());
            assertEquals("BACKEND_GIFT", row.getReceiveType());
        }
    }

    @Test
    void grantForAdjustDoesNotThrowLimitPerUserWhenExistingIsInvalid() {
        assertDoesNotThrow(() -> service.grantForAdjust(1001L, 10L, 2));

        List<MarketingCouponUser> saved = capturedSaves();
        assertEquals(2, saved.size());
        assertEquals("UNUSED", saved.get(0).getUseStatus());
        assertEquals("UNUSED", saved.get(1).getUseStatus());
    }

    private List<MarketingCouponUser> capturedSaves() {
        ArgumentCaptor<MarketingCouponUser> captor = ArgumentCaptor.forClass(MarketingCouponUser.class);
        verify(marketingCouponUserService, times(2)).save(captor.capture());
        return captor.getAllValues();
    }

    private static MarketingCoupon limitedCoupon() {
        MarketingCoupon coupon = new MarketingCoupon();
        coupon.setId(10L);
        coupon.setCouponName("满减券");
        coupon.setStatus("ENABLED");
        coupon.setLimitPerUser(1);
        coupon.setIsLimited("YES");
        coupon.setRemainCount(0);
        coupon.setReceiveCount(1);
        coupon.setValidType("AFTER_RECEIVE");
        coupon.setValidDays(7);
        return coupon;
    }
}
