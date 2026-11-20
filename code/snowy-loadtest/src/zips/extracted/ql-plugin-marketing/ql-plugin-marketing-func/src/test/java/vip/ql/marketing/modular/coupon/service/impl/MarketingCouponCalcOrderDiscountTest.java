package vip.ql.marketing.modular.coupon.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;
import vip.ql.marketing.modular.coupon.mapper.MarketingCouponMapper;
import vip.ql.marketing.modular.coupon.param.MarketingCouponCalcOrderParam;
import vip.ql.marketing.modular.coupon.result.MarketingCouponCalcResult;
import vip.ql.marketing.modular.coupon.service.MarketingCouponUserService;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 优惠券试算接口单元测试（C端 calcOrderDiscount）
 * 覆盖：券不存在、已使用、已过期、未达门槛、正常满减、正常折扣
 */
class MarketingCouponCalcOrderDiscountTest {

    private MarketingCouponServiceImpl service;
    private MarketingCouponUserService marketingCouponUserService;
    private MarketingCouponMapper marketingCouponMapper;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), MarketingCoupon.class);
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), MarketingCouponUser.class);
        service = new MarketingCouponServiceImpl();
        marketingCouponUserService = mock(MarketingCouponUserService.class);
        marketingCouponMapper = mock(MarketingCouponMapper.class);
        ReflectionTestUtils.setField(service, "marketingCouponUserService", marketingCouponUserService);
        ReflectionTestUtils.setField(service, "baseMapper", marketingCouponMapper);
    }

    @Test
    void calcDiscount_couponUserNotFound_returnsUnavailable() {
        when(marketingCouponUserService.getById(1L)).thenReturn(null);
        MarketingCouponCalcResult result = service.calcOrderDiscount(param(1001L, 1L, "100"));
        assertFalse(result.getAvailable());
        assertEquals("优惠券不存在", result.getMessage());
    }

    @Test
    void calcDiscount_couponBelongsToOtherUser_returnsUnavailable() {
        when(marketingCouponUserService.getById(1L)).thenReturn(couponUser(1002L, "UNUSED"));
        MarketingCouponCalcResult result = service.calcOrderDiscount(param(1001L, 1L, "100"));
        assertFalse(result.getAvailable());
        assertEquals("优惠券不存在", result.getMessage());
    }

    @Test
    void calcDiscount_couponUsed_returnsUnavailable() {
        when(marketingCouponUserService.getById(1L)).thenReturn(couponUser(1001L, "USED"));
        MarketingCouponCalcResult result = service.calcOrderDiscount(param(1001L, 1L, "100"));
        assertFalse(result.getAvailable());
        assertEquals("优惠券已使用或已过期", result.getMessage());
    }

    @Test
    void calcDiscount_couponExpired_returnsUnavailable() {
        MarketingCouponUser cu = couponUser(1001L, "UNUSED");
        cu.setValidEndTime(new Date(System.currentTimeMillis() - 86400_000L));
        when(marketingCouponUserService.getById(1L)).thenReturn(cu);
        when(marketingCouponMapper.selectById(10L)).thenReturn(enabledCoupon("FULL_REDUCTION"));
        MarketingCouponCalcResult result = service.calcOrderDiscount(param(1001L, 1L, "100"));
        assertFalse(result.getAvailable());
        assertEquals("优惠券已过期", result.getMessage());
    }

    @Test
    void calcDiscount_belowThreshold_returnsUnavailable() {
        when(marketingCouponUserService.getById(1L)).thenReturn(couponUser(1001L, "UNUSED"));
        MarketingCoupon coupon = enabledCoupon("FULL_REDUCTION");
        coupon.setThresholdType("AMOUNT");
        coupon.setMinAmount(new BigDecimal("100"));
        when(marketingCouponMapper.selectById(10L)).thenReturn(coupon);

        MarketingCouponCalcResult result = service.calcOrderDiscount(param(1001L, 1L, "50"));
        assertFalse(result.getAvailable());
        assertTrue(result.getMessage().contains("未达到使用门槛"));
    }

    @Test
    void calcDiscount_fullReductionCoupon_returnsCorrectDiscount() {
        when(marketingCouponUserService.getById(1L)).thenReturn(couponUser(1001L, "UNUSED"));
        MarketingCoupon coupon = enabledCoupon("FULL_REDUCTION");
        coupon.setThresholdType("AMOUNT");
        coupon.setMinAmount(new BigDecimal("100"));
        coupon.setFaceValue(new BigDecimal("20"));
        when(marketingCouponMapper.selectById(10L)).thenReturn(coupon);

        MarketingCouponCalcResult result = service.calcOrderDiscount(param(1001L, 1L, "200"));
        assertTrue(result.getAvailable());
        assertEquals(new BigDecimal("20"), result.getDiscountAmount());
        assertEquals(new BigDecimal("180"), result.getPayAmount());
    }

    @Test
    void calcDiscount_discountCoupon_returnsCorrectDiscount() {
        when(marketingCouponUserService.getById(1L)).thenReturn(couponUser(1001L, "UNUSED"));
        MarketingCoupon coupon = enabledCoupon("DISCOUNT");
        coupon.setFaceValue(new BigDecimal("80"));
        when(marketingCouponMapper.selectById(10L)).thenReturn(coupon);

        MarketingCouponCalcResult result = service.calcOrderDiscount(param(1001L, 1L, "100"));
        assertTrue(result.getAvailable());
        assertEquals(new BigDecimal("20.00"), result.getDiscountAmount());
        assertEquals(new BigDecimal("80.00"), result.getPayAmount());
    }

    private MarketingCouponCalcOrderParam param(Long userId, Long couponUserId, String amount) {
        MarketingCouponCalcOrderParam p = new MarketingCouponCalcOrderParam();
        p.setUserId(userId);
        p.setCouponUserId(couponUserId);
        p.setOrderAmount(new BigDecimal(amount));
        return p;
    }

    private MarketingCouponUser couponUser(Long userId, String useStatus) {
        MarketingCouponUser cu = new MarketingCouponUser();
        cu.setId(1L);
        cu.setUserId(userId);
        cu.setCouponId(10L);
        cu.setUseStatus(useStatus);
        return cu;
    }

    private MarketingCoupon enabledCoupon(String couponType) {
        MarketingCoupon c = new MarketingCoupon();
        c.setId(10L);
        c.setStatus("ENABLED");
        c.setCouponType(couponType);
        c.setApplyType("ALL");
        return c;
    }
}
