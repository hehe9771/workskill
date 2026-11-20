package vip.ql.clientboundary;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;
import vip.ql.finance.modular.currency.result.FinanceCurrencyAccountClientResult;
import vip.ql.finance.modular.currency.result.FinanceCurrencyFlowClientResult;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;
import vip.ql.marketing.modular.coupon.result.MarketingCouponClaimClientResult;
import vip.ql.marketing.modular.coupon.result.MarketingCouponUserClientResult;
import vip.ql.member.modular.address.entity.MemberUserAddress;
import vip.ql.member.modular.address.result.MemberUserAddressClientResult;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.result.MemberBalanceLogClientResult;
import vip.ql.member.modular.cart.entity.MemberUserCart;
import vip.ql.member.modular.cart.result.MemberUserCartClientResult;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.points.result.MemberPointsLogClientResult;
import vip.ql.shopconfig.modular.region.entity.ShopConfigRegion;
import vip.ql.shopconfig.modular.region.result.ShopConfigRegionClientResult;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LegacyClientResultMappingTest {

    @Test
    void resultShapesMatchWaterClientContracts() {
        assertFields(MemberUserAddressClientResult.class, "id", "receiverName", "receiverPhone", "province",
                "city", "district", "detailAddress", "isDefault");
        assertFields(MemberUserCartClientResult.class, "id", "productId", "skuId", "quantity", "productName",
                "specDesc", "mainImage", "price", "skuStock");
        assertFields(MemberBalanceLogClientResult.class, "id", "createTime", "scene", "amount", "afterBalance",
                "description", "remark", "orderNo");
        assertFields(MemberPointsLogClientResult.class, "id", "createTime", "scene", "pointsChange", "afterPoints",
                "description", "remark", "orderNo");
        assertFields(FinanceCurrencyAccountClientResult.class, "id", "currencyCode", "balance", "frozenBalance", "status");
        assertFields(FinanceCurrencyFlowClientResult.class, "id", "createTime", "currencyCode", "changeAmount",
                "balanceAfter", "bizType", "remark");
        assertFields(MarketingCouponClaimClientResult.class, "id", "couponName", "couponType", "faceValue", "minAmount",
                "validType", "validDays", "validStartTime", "validEndTime", "applyScopeNames", "canReceive",
                "userReceivedCount");
        assertFields(MarketingCouponUserClientResult.class, "id", "couponId", "useStatus", "validStartTime",
                "validEndTime", "couponName", "couponType", "faceValue", "discountAmount");
        assertFields(ShopConfigRegionClientResult.class, "id", "parentId", "regionName", "regionLevel", "sortCode",
                "status", "children");
    }

    @Test
    void memberMappingsKeepDisplayFieldsAndDropOwnershipData() {
        MemberUserAddress address = new MemberUserAddress();
        address.setId(1L);
        address.setTenantId("tenant-secret");
        address.setUserId(1001L);
        address.setReceiverName("张三");
        address.setReceiverPhone("13800000000");
        address.setProvince("广东省");
        address.setCity("深圳市");
        address.setDistrict("南山区");
        address.setDetailAddress("科技园1号");
        address.setIsDefault("Y");
        MemberUserAddressClientResult addressResult = MemberUserAddressClientResult.from(address);
        assertEquals(1L, addressResult.getId());
        assertEquals("张三", addressResult.getReceiverName());
        assertEquals("科技园1号", addressResult.getDetailAddress());

        MemberUserCart cart = new MemberUserCart();
        cart.setId(1L);
        cart.setTenantId("tenant-secret");
        cart.setUserId(1001L);
        cart.setProductId(100L);
        cart.setSkuId(200L);
        cart.setQuantity(2);
        cart.setProductName("饮用水");
        cart.setSpecDesc("12瓶");
        cart.setMainImage("image.png");
        cart.setPrice(new BigDecimal("19.90"));
        cart.setSkuStock(88);
        MemberUserCartClientResult cartResult = MemberUserCartClientResult.from(cart);
        assertEquals(200L, cartResult.getSkuId());
        assertEquals(new BigDecimal("19.90"), cartResult.getPrice());
        assertEquals(88, cartResult.getSkuStock());
    }

    @Test
    void logAndCurrencyMappingsPreservePaginationMetadata() {
        Date createTime = new Date(123456789L);
        MemberPointsLog points = new MemberPointsLog();
        points.setId(1L);
        points.setTenantId("tenant-secret");
        points.setUserId(1001L);
        points.setOrderId(9001L);
        points.setOrderNo("SO-001");
        points.setCreateTime(createTime);
        points.setScene("ORDER");
        points.setPointsChange(10);
        points.setAfterPoints(110);

        Page<MemberPointsLog> sourcePage = new Page<>(3, 7, 31);
        sourcePage.setRecords(List.of(points));
        Page<MemberPointsLogClientResult> resultPage = new Page<>(sourcePage.getCurrent(), sourcePage.getSize(),
                sourcePage.getTotal());
        resultPage.setRecords(sourcePage.getRecords().stream().map(MemberPointsLogClientResult::from).toList());
        assertEquals(3, resultPage.getCurrent());
        assertEquals(7, resultPage.getSize());
        assertEquals(31, resultPage.getTotal());
        assertEquals(5, resultPage.getPages());
        assertEquals("SO-001", resultPage.getRecords().get(0).getOrderNo());

        MemberBalanceLog balance = new MemberBalanceLog();
        balance.setId(1L);
        balance.setAmount(new BigDecimal("20.00"));
        balance.setAfterBalance(new BigDecimal("120.00"));
        assertEquals(new BigDecimal("120.00"), MemberBalanceLogClientResult.from(balance).getAfterBalance());

        FinanceUserCurrencyAccount account = new FinanceUserCurrencyAccount();
        account.setId(1L);
        account.setUserId(1001L);
        account.setCurrencyCode("CNY");
        account.setBalance(new BigDecimal("100.00"));
        account.setFrozenBalance(new BigDecimal("8.00"));
        account.setStatus("NORMAL");
        assertEquals("CNY", FinanceCurrencyAccountClientResult.from(account).getCurrencyCode());

        FinanceCurrencyTradeFlow flow = new FinanceCurrencyTradeFlow();
        flow.setId(1L);
        flow.setBizId("biz-internal-secret");
        flow.setChangeAmount(new BigDecimal("-10.00"));
        flow.setBalanceAfter(new BigDecimal("90.00"));
        flow.setBizType("ORDER_PAY");
        assertEquals("ORDER_PAY", FinanceCurrencyFlowClientResult.from(flow).getBizType());
    }

    @Test
    void couponAndRegionMappingsKeepOnlyClientFacingData() {
        MarketingCoupon coupon = new MarketingCoupon();
        coupon.setId(1L);
        coupon.setTenantId("tenant-secret");
        coupon.setCouponName("满100减20");
        coupon.setCouponType("FULL_REDUCTION");
        coupon.setFaceValue(new BigDecimal("20.00"));
        coupon.setApplyScopeNames("全部商品");
        coupon.setCanReceive(true);
        coupon.setUserReceivedCount(0);
        MarketingCouponClaimClientResult claimResult = MarketingCouponClaimClientResult.from(coupon);
        assertEquals("满100减20", claimResult.getCouponName());
        assertEquals("全部商品", claimResult.getApplyScopeNames());

        MarketingCouponUser userCoupon = new MarketingCouponUser();
        userCoupon.setId(1L);
        userCoupon.setUserId(1001L);
        userCoupon.setOrderId(9001L);
        userCoupon.setCouponId(1L);
        userCoupon.setUseStatus("UNUSED");
        userCoupon.setDiscountAmount(new BigDecimal("20.00"));
        MarketingCouponUserClientResult userResult = MarketingCouponUserClientResult.from(userCoupon);
        assertEquals(1L, userResult.getCouponId());
        assertEquals("UNUSED", userResult.getUseStatus());

        ShopConfigRegion child = new ShopConfigRegion();
        child.setId(2L);
        child.setParentId(1L);
        child.setRegionName("深圳市");
        child.setChildren(null);
        ShopConfigRegion parent = new ShopConfigRegion();
        parent.setId(1L);
        parent.setTenantId("tenant-secret");
        parent.setRegionName("广东省");
        parent.setChildren(List.of(child));
        ShopConfigRegionClientResult regionResult = ShopConfigRegionClientResult.from(parent);
        assertEquals("深圳市", regionResult.getChildren().get(0).getRegionName());
        assertNull(regionResult.getChildren().get(0).getChildren());
    }

    private static void assertFields(Class<?> type, String... expected) {
        Set<String> actual = Arrays.stream(type.getDeclaredFields()).map(Field::getName).collect(Collectors.toSet());
        assertEquals(Set.of(expected), actual, () -> type.getSimpleName() + " public shape changed");
    }
}
