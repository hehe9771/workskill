package vip.ql.marketing.modular.coupon.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.param.MarketingCouponClientClaimPageParam;
import vip.ql.marketing.modular.coupon.service.MarketingCouponUserService;
import vip.ql.shop.modular.brand.service.ShopBrandService;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;
import vip.ql.shop.modular.productcategory.service.ShopProductCategoryService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MarketingCouponClientClaimPageTest {

    private StubMarketingCouponService service;

    @BeforeEach
    void setUp() {
        service = new StubMarketingCouponService();
        MarketingCouponUserService couponUserService = mock(MarketingCouponUserService.class);
        when(couponUserService.count(any())).thenReturn(0L);

        ShopProductCategoryService categoryService = mock(ShopProductCategoryService.class);
        ShopProductCategory category = new ShopProductCategory();
        category.setId(1L);
        category.setCategoryName("饮用水");
        when(categoryService.listByIds(any())).thenReturn(List.of(category));

        ReflectionTestUtils.setField(service, "marketingCouponUserService", couponUserService);
        ReflectionTestUtils.setField(service, "shopProductCategoryService", categoryService);
        ReflectionTestUtils.setField(service, "shopProductService", mock(ShopProductService.class));
        ReflectionTestUtils.setField(service, "shopBrandService", mock(ShopBrandService.class));
        service.coupons = List.of(coupon(1L), coupon(2L), coupon(3L));
    }

    @Test
    void claimPageUsesRequestedPageAndFillsScopeNamesForCurrentRecords() {
        MarketingCouponClientClaimPageParam param = new MarketingCouponClientClaimPageParam();
        param.setCurrent(2);
        param.setSize(1);

        Page<MarketingCoupon> result = service.clientClaimPage(1001L, param);

        assertEquals(2, result.getCurrent());
        assertEquals(1, result.getSize());
        assertEquals(3, result.getTotal());
        assertEquals(3, result.getPages());
        assertEquals(List.of(2L), result.getRecords().stream().map(MarketingCoupon::getId).toList());
        assertEquals("饮用水", result.getRecords().get(0).getApplyScopeNames());
    }

    @Test
    void claimPageKeepsTotalAndReturnsEmptyRecordsBeyondLastPage() {
        MarketingCouponClientClaimPageParam param = new MarketingCouponClientClaimPageParam();
        param.setCurrent(4);
        param.setSize(1);

        Page<MarketingCoupon> result = service.clientClaimPage(1001L, param);

        assertEquals(3, result.getTotal());
        assertEquals(4, result.getCurrent());
        assertEquals(List.of(), result.getRecords());
    }

    private static MarketingCoupon coupon(Long id) {
        MarketingCoupon coupon = new MarketingCoupon();
        coupon.setId(id);
        coupon.setReceiveTimeType("UNLIMITED");
        coupon.setIsLimited("NO");
        coupon.setLimitPerUser(1);
        coupon.setApplyType("CATEGORY");
        coupon.setApplyScopeIds("1");
        return coupon;
    }

    private static class StubMarketingCouponService extends MarketingCouponServiceImpl {

        private List<MarketingCoupon> coupons;

        @Override
        public List<MarketingCoupon> list(Wrapper<MarketingCoupon> queryWrapper) {
            return coupons;
        }
    }
}
