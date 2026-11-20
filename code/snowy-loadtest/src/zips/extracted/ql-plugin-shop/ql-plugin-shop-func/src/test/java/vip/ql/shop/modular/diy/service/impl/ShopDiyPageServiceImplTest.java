package vip.ql.shop.modular.diy.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.service.MarketingCouponService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import vip.ql.common.exception.CommonException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ShopDiyPageServiceImplTest {

    private MarketingCouponService couponService;
    private ShopDiyPageServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, MarketingCoupon.class);
    }

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        couponService = mock(MarketingCouponService.class);
        ObjectProvider<MarketingCouponService> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(couponService);
        service = new ShopDiyPageServiceImpl();
        ReflectionTestUtils.setField(service, "marketingCouponServiceProvider", provider);
    }

    @Test
    void slimWidgetsRemovesCouponListWithoutChangingGoodsSlimming() {
        JSONArray widgets = JSONUtil.parseArray("""
                [
                  {"name":"coupon","couponList":{"ids":["c1"],"list":[{"id":"c1"}]}},
                  {"name":"goodList","goodsList":{"ids":["g1"],"list":[{"id":"g1"}]},"productList":[{"id":"g1"}]}
                ]
                """);

        ReflectionTestUtils.invokeMethod(service, "slimWidgets", widgets);

        assertFalse(widgets.getJSONObject(0).getJSONObject("couponList").containsKey("list"));
        assertFalse(widgets.getJSONObject(1).getJSONObject("goodsList").containsKey("list"));
        assertFalse(widgets.getJSONObject(1).containsKey("productList"));
    }

    @Test
    void hydrateWidgetsFillsSlimEnabledCouponsAndHonorsLimit() {
        MarketingCoupon coupon = coupon(1L);
        when(couponService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(coupon));
        JSONArray widgets = JSONUtil.parseArray("""
                [{"name":"coupon","pickType":"auto","numberConfig":{"val":2},"couponList":{"ids":[]}}]
                """);

        ReflectionTestUtils.invokeMethod(service, "hydrateWidgets", widgets, true);

        JSONArray list = widgets.getJSONObject(0).getJSONObject("couponList").getJSONArray("list");
        assertEquals(1, list.size());
        JSONObject item = list.getJSONObject(0);
        assertEquals("1", item.getStr("id"));
        assertEquals("测试券", item.getStr("name"));
        assertEquals(new BigDecimal("10"), item.getBigDecimal("faceValue"));
        assertFalse(item.containsKey("applyScopeIds"));

        ArgumentCaptor<LambdaQueryWrapper<MarketingCoupon>> wrapperCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        org.mockito.Mockito.verify(couponService).list(wrapperCaptor.capture());
        String sql = wrapperCaptor.getValue().getSqlSegment();
        assertTrue(sql.contains("status"));
        assertTrue(sql.contains("receive_type"));
        assertTrue(sql.contains("receive_time_type"));
        assertTrue(sql.contains("receive_start_time"));
        assertTrue(sql.contains("receive_end_time"));
        assertTrue(sql.contains("is_limited"));
        assertTrue(sql.contains("remain_count"));
        assertTrue(sql.contains("limit 2"));
    }

    @Test
    void normalizeFixedMemberFillsMissingMetrics() {
        JSONObject out = ReflectionTestUtils.invokeMethod(service, "normalizeFixed", "member", "{}");
        assertTrue(out.getJSONObject("metrics").getJSONArray("items").size() >= 4);
        assertEquals(true, out.getJSONObject("order").getBool("show"));
    }

    @Test
    void normalizeFixedCategoryDefaults() {
        JSONObject out = ReflectionTestUtils.invokeMethod(service, "normalizeFixed", "category", "{\"level\":3}");
        assertEquals(3, out.getInt("level"));
        assertEquals(1, out.getInt("layout"));
        assertTrue(out.getBool("showSearch"));
    }

    @Test
    void normalizeFixedRejectsUnknownCode() {
        assertThrows(CommonException.class,
                () -> ReflectionTestUtils.invokeMethod(service, "normalizeFixed", "nope", "{}"));
    }

    @Test
    void hydrateWidgetsReturnsEmptyCouponListWhenMarketingUnavailable() {
        when(couponService.list(any(LambdaQueryWrapper.class))).thenThrow(new IllegalStateException("unavailable"));
        JSONArray widgets = JSONUtil.parseArray("""
                [{"name":"coupon","pickType":"ids","numberConfig":{"val":5},"couponList":{"ids":["c1"]}}]
                """);

        ReflectionTestUtils.invokeMethod(service, "hydrateWidgets", widgets, true);

        assertTrue(widgets.getJSONObject(0).getJSONObject("couponList").getJSONArray("list").isEmpty());
    }

    private MarketingCoupon coupon(Long id) {
        MarketingCoupon coupon = new MarketingCoupon();
        coupon.setId(id);
        coupon.setCouponName("测试券");
        coupon.setFaceValue(new BigDecimal("10"));
        coupon.setCouponType("FULL_REDUCTION");
        coupon.setMinAmount(new BigDecimal("100"));
        coupon.setStatus("ENABLED");
        coupon.setApplyScopeIds("secret-heavy-field");
        return coupon;
    }
}
