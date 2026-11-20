package vip.ql.member.modular.user.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.modular.investment.mapper.BizEarningRecordMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.member.api.MemberSignInSupportApi;
import vip.ql.member.api.result.MemberSignInRewardLogResult;
import vip.ql.member.modular.user.param.MemberUserCommissionPageParam;
import vip.ql.member.modular.user.param.MemberUserLotteryDetailParam;
import vip.ql.member.modular.user.param.MemberUserLotteryPageParam;
import vip.ql.member.modular.user.result.MemberUserCommissionItemResult;
import vip.ql.member.modular.user.result.MemberUserLotteryDetailResult;
import vip.ql.member.modular.user.result.MemberUserLotteryItemResult;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;
import vip.ql.order.modular.manage.param.ShopOrderPageParam;
import vip.ql.order.modular.manage.result.ShopOrderManagePageWrapResult;
import vip.ql.signin.api.SignInApi;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MemberUserCommissionLotteryServiceTest {

    @Test
    void mapSettleStatus() {
        assertEquals("settled", MemberUserServiceImpl.mapAllocSettleStatus("SETTLED"));
        assertEquals("settled", MemberUserServiceImpl.mapAllocSettleStatus(" settled "));
        assertEquals("failed", MemberUserServiceImpl.mapAllocSettleStatus("FAILED"));
        assertEquals("failed", MemberUserServiceImpl.mapAllocSettleStatus(" failed "));
        assertEquals("pending", MemberUserServiceImpl.mapAllocSettleStatus("PENDING"));
        assertEquals("pending", MemberUserServiceImpl.mapAllocSettleStatus(null));
    }

    @Test
    void commissionPageAggregatesOrderAndProductData() {
        OrderApi orderApi = mock(OrderApi.class);
        MemberUserServiceImpl service = service(orderApi, mock(SignInApi.class));

        ShopOrderAllocDetail alloc = new ShopOrderAllocDetail();
        alloc.setId(9001L);
        alloc.setOrderId(8001L);
        alloc.setOrderNo("alloc-no");
        alloc.setAllocAmount(new BigDecimal("12.30"));
        alloc.setSettleStatus("SETTLED");
        alloc.setCreateTime(new Date(1765341296000L));
        Page<ShopOrderAllocDetail> allocPage = new Page<>(1, 10, 1);
        allocPage.setRecords(List.of(alloc));
        when(orderApi.pageAllocDetails(any())).thenReturn(allocPage);

        ShopOrder order = new ShopOrder();
        order.setId(8001L);
        order.setOrderNo("order-no");
        order.setUserId(7001L);
        when(orderApi.listByIds(List.of(8001L))).thenReturn(List.of(order));

        ShopOrderProduct product = new ShopOrderProduct();
        product.setOrderId(8001L);
        product.setProductName("山泉水");
        when(orderApi.listProductsByOrderIds(List.of(8001L))).thenReturn(List.of(product));

        MemberUserCommissionPageParam param = new MemberUserCommissionPageParam();
        param.setUserId(1586377777L);
        param.setCurrent(1);
        param.setSize(10);
        Page<MemberUserCommissionItemResult> result = service.commissionPage(param);

        assertEquals(1, result.getTotal());
        MemberUserCommissionItemResult row = result.getRecords().get(0);
        assertEquals(9001L, row.getId());
        assertEquals("order-no", row.getOrderNo());
        assertEquals(7001L, row.getBuyerUserId());
        assertEquals("山泉水", row.getProductSummary());
        assertEquals(new BigDecimal("12.30"), row.getCommissionAmount());
        assertEquals("settled", row.getStatus());
        assertEquals("2025-12-10 12:34:56", row.getCreateTime());
    }

    @Test
    void commissionPageForwardsOrderTypeAndScene() {
        OrderApi orderApi = mock(OrderApi.class);
        MemberUserServiceImpl service = service(orderApi, mock(SignInApi.class));
        Page<ShopOrderAllocDetail> allocPage = new Page<>(1, 10, 0);
        allocPage.setRecords(List.of());
        when(orderApi.pageAllocDetails(argThat(param -> param != null
                && "SO-1".equals(param.getOrderNo())
                && "88".equals(param.getBuyerCid())
                && "FIRST".equals(param.getAllocOrderType())
                && "SIGN".equals(param.getCommissionScene())))).thenReturn(allocPage);

        MemberUserCommissionPageParam param = new MemberUserCommissionPageParam();
        param.setUserId(1L);
        param.setOrderNo("SO-1");
        param.setBuyerCid("88");
        param.setOrderType("FIRST");
        param.setScene("SIGN");
        service.commissionPage(param);

        assertEquals("体验单", MemberUserServiceImpl.commissionOrderTypeLabel("FIRST"));
        assertEquals("复购单", MemberUserServiceImpl.commissionOrderTypeLabel("REPURCHASE"));
        assertEquals("推广佣金", MemberUserServiceImpl.commissionSceneLabel("PROMOTION_COMMISSION"));
        assertEquals("后台操作", MemberUserServiceImpl.commissionSceneLabel("COMMISSION_ADJUST"));
        assertEquals("签到佣金", MemberUserServiceImpl.commissionSceneLabel("FIRST_ORDER_LOTTERY"));
        assertEquals("拓客佣金", MemberUserServiceImpl.commissionSceneLabel("ACQUISITION_COMMISSION"));
        assertEquals("商城分润", MemberUserServiceImpl.commissionSceneLabel("SHOP_ORDER"));
        assertEquals("配送费", MemberUserServiceImpl.commissionSceneLabel("DELIVERY_ORDER"));
        assertEquals("仓储费", MemberUserServiceImpl.commissionSceneLabel("DELIVERY_FEE"));
    }

    @Test
    void commissionPageLabelsSignInCommission() {
        OrderApi orderApi = mock(OrderApi.class);
        MemberUserServiceImpl service = service(orderApi, mock(SignInApi.class));

        ShopOrderAllocDetail alloc = new ShopOrderAllocDetail();
        alloc.setId(9002L);
        alloc.setOrderId(8001L);
        alloc.setOrderNo("sign-order");
        alloc.setAllocAmount(new BigDecimal("6.00"));
        alloc.setSettleStatus("SETTLED");
        alloc.setRevenueType("FIRST_ORDER_LOTTERY");
        alloc.setRoleCode("custom_stationmaster");
        Page<ShopOrderAllocDetail> allocPage = new Page<>(1, 10, 1);
        allocPage.setRecords(List.of(alloc));
        when(orderApi.pageAllocDetails(any())).thenReturn(allocPage);
        when(orderApi.listByIds(List.of(8001L))).thenReturn(List.of());
        when(orderApi.listProductsByOrderIds(List.of(8001L))).thenReturn(List.of());

        MemberUserCommissionPageParam param = new MemberUserCommissionPageParam();
        param.setUserId(1586377777L);
        Page<MemberUserCommissionItemResult> result = service.commissionPage(param);

        assertEquals("红包签到", result.getRecords().get(0).getProductSummary());
        assertEquals(new BigDecimal("6.00"), result.getRecords().get(0).getCommissionAmount());
    }

    @Test
    void commissionPageUsesMallOrderWhenProductMissing() {
        OrderApi orderApi = mock(OrderApi.class);
        MemberUserServiceImpl service = service(orderApi, mock(SignInApi.class));

        ShopOrderAllocDetail alloc = new ShopOrderAllocDetail();
        alloc.setId(9001L);
        alloc.setOrderId(8001L);
        Page<ShopOrderAllocDetail> allocPage = new Page<>(1, 10, 1);
        allocPage.setRecords(List.of(alloc));
        when(orderApi.pageAllocDetails(any())).thenReturn(allocPage);
        when(orderApi.listByIds(List.of(8001L))).thenReturn(List.of());
        when(orderApi.listProductsByOrderIds(List.of(8001L))).thenReturn(List.of());

        MemberUserCommissionPageParam param = new MemberUserCommissionPageParam();
        param.setUserId(1586377777L);
        Page<MemberUserCommissionItemResult> result = service.commissionPage(param);

        assertEquals("商城订单", result.getRecords().get(0).getProductSummary());
    }

    @Test
    void commissionPageMergesBizEarningRecords() {
        OrderApi orderApi = mock(OrderApi.class);
        MemberUserServiceImpl service = service(orderApi, mock(SignInApi.class));

        ShopOrderAllocDetail alloc = new ShopOrderAllocDetail();
        alloc.setId(9001L);
        alloc.setOrderId(8001L);
        alloc.setOrderNo("mall-no");
        alloc.setAllocAmount(new BigDecimal("12.30"));
        alloc.setSettleStatus("SETTLED");
        alloc.setCreateTime(new Date(1765341296000L));
        Page<ShopOrderAllocDetail> allocPage = new Page<>(1, 10, 1);
        allocPage.setRecords(List.of(alloc));
        when(orderApi.pageAllocDetails(any())).thenReturn(allocPage);
        when(orderApi.listByIds(List.of(8001L))).thenReturn(List.of());
        when(orderApi.listProductsByOrderIds(List.of(8001L))).thenReturn(List.of());

        vip.ql.biz.modular.investment.entity.BizEarningRecord biz =
                new vip.ql.biz.modular.investment.entity.BizEarningRecord();
        biz.setId(7001L);
        biz.setUserId(1586377777L);
        biz.setSourceOrderNo("BIZ202610311503253168");
        biz.setEarnAmount(new BigDecimal("7000"));
        biz.setEarnType("biz_order");
        biz.setStatus("settled");
        biz.setCreateTime(new Date(1765341296000L + 60_000L));
        BizEarningRecordMapper earningRecordMapper = mock(BizEarningRecordMapper.class);
        Page<vip.ql.biz.modular.investment.entity.BizEarningRecord> bizPage = new Page<>(1, 10, 1);
        bizPage.setRecords(List.of(biz));
        when(earningRecordMapper.selectPage(any(), any())).thenReturn(bizPage);
        ReflectionTestUtils.setField(service, "bizEarningRecordMapper", earningRecordMapper);

        MemberUserCommissionPageParam param = new MemberUserCommissionPageParam();
        param.setUserId(1586377777L);
        param.setCurrent(1);
        param.setSize(10);
        Page<MemberUserCommissionItemResult> result = service.commissionPage(param);

        assertEquals(2, result.getTotal());
        assertEquals(2, result.getRecords().size());
        // 招商记录时间更晚，排在前面
        MemberUserCommissionItemResult bizRow = result.getRecords().get(0);
        assertEquals("biz", bizRow.getSourceType());
        assertEquals("BIZ202610311503253168", bizRow.getOrderNo());
        assertEquals("招商订单", bizRow.getProductSummary());
        assertEquals("招商分佣", bizRow.getSceneLabel());
        assertEquals(new BigDecimal("7000"), bizRow.getCommissionAmount());
        assertEquals("settled", bizRow.getStatus());
        assertEquals("mall", result.getRecords().get(1).getSourceType());
    }

    @Test
    void commissionPageSkipsBizWhenMallOnlyFilterSet() {
        OrderApi orderApi = mock(OrderApi.class);
        MemberUserServiceImpl service = service(orderApi, mock(SignInApi.class));
        Page<ShopOrderAllocDetail> allocPage = new Page<>(1, 10, 0);
        allocPage.setRecords(List.of());
        when(orderApi.pageAllocDetails(any())).thenReturn(allocPage);

        BizEarningRecordMapper earningRecordMapper = mock(BizEarningRecordMapper.class);
        ReflectionTestUtils.setField(service, "bizEarningRecordMapper", earningRecordMapper);

        MemberUserCommissionPageParam param = new MemberUserCommissionPageParam();
        param.setUserId(1586377777L);
        param.setOrderType("FIRST");
        service.commissionPage(param);

        org.mockito.Mockito.verify(earningRecordMapper,
                org.mockito.Mockito.never()).selectPage(any(), any());
    }

    @Test
    void commissionStatMapMergesBizEarnings() {
        OrderApi orderApi = mock(OrderApi.class);
        MemberUserServiceImpl service = service(orderApi, mock(SignInApi.class));
        when(orderApi.listCommissionStatsByUserIds(any())).thenReturn(List.of(
                java.util.Map.of("userId", 1586377777L, "settledAmount", 10, "pendingAmount", 5)));

        vip.ql.biz.modular.investment.entity.BizEarningRecord settled =
                new vip.ql.biz.modular.investment.entity.BizEarningRecord();
        settled.setUserId(1586377777L);
        settled.setEarnAmount(new BigDecimal("7000"));
        settled.setEarnType("biz_order");
        settled.setStatus("settled");
        vip.ql.biz.modular.investment.entity.BizEarningRecord pending =
                new vip.ql.biz.modular.investment.entity.BizEarningRecord();
        pending.setUserId(1586377777L);
        pending.setEarnAmount(new BigDecimal("300"));
        pending.setEarnType("biz_order");
        pending.setStatus("pending");
        vip.ql.biz.modular.investment.entity.BizEarningRecord cancelled =
                new vip.ql.biz.modular.investment.entity.BizEarningRecord();
        cancelled.setUserId(1586377777L);
        cancelled.setEarnAmount(new BigDecimal("999"));
        cancelled.setEarnType("biz_order");
        cancelled.setStatus("cancelled");
        BizEarningRecordMapper earningRecordMapper = mock(BizEarningRecordMapper.class);
        when(earningRecordMapper.selectList(any())).thenReturn(List.of(settled, pending, cancelled));
        ReflectionTestUtils.setField(service, "bizEarningRecordMapper", earningRecordMapper);

        @SuppressWarnings("unchecked")
        java.util.Map<Long, ?> statMap = (java.util.Map<Long, ?>) ReflectionTestUtils.invokeMethod(
                service, "loadCommissionStatMap", List.of(1586377777L));

        Object stat = statMap.get(1586377777L);
        // 商城 10/5 + 招商 settled 7000 / pending 300；cancelled 不计
        assertEquals(new BigDecimal("7010"), ReflectionTestUtils.getField(stat, "settled"));
        assertEquals(new BigDecimal("305"), ReflectionTestUtils.getField(stat, "pending"));
    }

    @Test
    void mapBizEarningStatusCoversAllValues() {
        assertEquals("settled", MemberUserServiceImpl.mapBizEarningStatus("settled"));
        assertEquals("pending", MemberUserServiceImpl.mapBizEarningStatus("PENDING"));
        assertEquals("pending", MemberUserServiceImpl.mapBizEarningStatus(null));
        assertEquals("failed", MemberUserServiceImpl.mapBizEarningStatus("cancelled"));
        assertEquals("failed", MemberUserServiceImpl.mapBizEarningStatus("reversed"));
    }

    @Test
    void pointsExchangePageForcesPointsOrderAndUser() {
        OrderApi orderApi = mock(OrderApi.class);
        MemberUserServiceImpl service = service(orderApi, mock(SignInApi.class));
        ShopOrderManagePageWrapResult wrap = new ShopOrderManagePageWrapResult();
        when(orderApi.managePage(argThat((ShopOrderPageParam p) -> p != null
                && Objects.equals(1L, p.getUserId())
                && Integer.valueOf(2).equals(p.getCurrent())
                && Integer.valueOf(20).equals(p.getSize())
                && "Y".equals(p.getIsPointsOrder())))).thenReturn(wrap);

        ShopOrderPageParam param = new ShopOrderPageParam();
        param.setUserId(1L);
        param.setCurrent(2);
        param.setSize(20);
        param.setIsPointsOrder("N");

        assertSame(wrap, service.pointsExchangePage(param));
    }

    @Test
    void lotteryPageAggregatesOrderDataAndRemainingChance() {
        OrderApi orderApi = mock(OrderApi.class);
        SignInApi signInApi = mock(SignInApi.class);
        MemberUserServiceImpl service = service(orderApi, signInApi);

        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(1L);
        sign.setUserId(1001L);
        sign.setOrderId(1L);
        sign.setTotalSignTimes(3);
        sign.setSignedTimes(1);
        sign.setGrantedBalance(new BigDecimal("6.66"));
        sign.setStatus("ACTIVE");
        sign.setCreateTime(new Date(1765341296000L));
        Page<MemberFirstOrderSign> signPage = new Page<>(1, 10, 1);
        signPage.setRecords(List.of(sign));
        when(signInApi.pagePackages(any())).thenReturn(signPage);

        ShopOrder order = new ShopOrder();
        order.setId(1L);
        order.setOrderNo("order-no");
        when(orderApi.listByIds(List.of(1L))).thenReturn(List.of(order));

        MemberUserLotteryPageParam param = new MemberUserLotteryPageParam();
        param.setUserId(1001L);
        Page<MemberUserLotteryItemResult> result = service.lotteryPage(param);

        MemberUserLotteryItemResult row = result.getRecords().get(0);
        assertEquals(1L, row.getId());
        assertEquals("order-no", row.getOrderNo());
        assertEquals(3, row.getTotalChance());
        assertEquals(1, row.getUsedChance());
        assertEquals(2, row.getRemainingChance());
        assertEquals(new BigDecimal("6.66"), row.getGrantedAmount());
        assertEquals("ACTIVE", row.getStatus());
        assertEquals("进行中", row.getStatusLabel());
        assertEquals("2025-12-10 12:34:56", row.getCreateTime());
    }

    @Test
    void lotteryDetailRejectsOtherUsersPackage() {
        SignInApi signInApi = mock(SignInApi.class);
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(1L);
        sign.setUserId(9999L);
        when(signInApi.getPackageById(1L)).thenReturn(sign);
        MemberUserServiceImpl service = service(mock(OrderApi.class), signInApi);
        MemberUserLotteryDetailParam p = new MemberUserLotteryDetailParam();
        p.setId(1L);
        p.setUserId(1001L);

        assertThrows(CommonException.class, () -> service.lotteryDetail(p));
    }

    @Test
    void lotteryDetailReturnsRewardDrawRecords() {
        OrderApi orderApi = mock(OrderApi.class);
        SignInApi signInApi = mock(SignInApi.class);
        MemberUserServiceImpl service = service(orderApi, signInApi);
        MemberSignInSupportApi supportApi = mock(MemberSignInSupportApi.class);
        ReflectionTestUtils.setField(service, "memberSignInSupportApi", supportApi);

        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(1L);
        sign.setUserId(1001L);
        sign.setOrderId(1L);
        sign.setTotalSignTimes(2);
        sign.setSignedTimes(2);
        sign.setGrantedBalance(new BigDecimal("8.88"));
        when(signInApi.getPackageById(1L)).thenReturn(sign);

        ShopOrder order = new ShopOrder();
        order.setId(1L);
        order.setOrderNo("order-no");
        when(orderApi.listByIds(List.of(1L))).thenReturn(List.of(order));

        MemberSignInRewardLogResult log = new MemberSignInRewardLogResult();
        log.setId(8001L);
        log.setAmount(new BigDecimal("3.33"));
        log.setDescription("抽奖奖励");
        log.setCreateTime("2025-12-10 12:34:56");
        log.setAccount("BALANCE");
        log.setSignedTimes(1);
        when(supportApi.listRewardLogs(any())).thenReturn(List.of(log));

        MemberUserLotteryDetailParam param = new MemberUserLotteryDetailParam();
        param.setId(1L);
        param.setUserId(1001L);
        MemberUserLotteryDetailResult result = service.lotteryDetail(param);

        assertEquals("order-no", result.getOrderNo());
        assertEquals(0, result.getRemainingChance());
        assertEquals(1, result.getRecords().size());
        assertEquals(8001L, result.getRecords().get(0).getId());
        assertEquals(new BigDecimal("3.33"), result.getRecords().get(0).getAmount());
        assertEquals("抽奖奖励", result.getRecords().get(0).getDescription());
        assertEquals("2025-12-10 12:34:56", result.getRecords().get(0).getCreateTime());
        assertEquals("BALANCE", result.getRecords().get(0).getAccount());
        assertEquals(1, result.getRecords().get(0).getSignedTimes());
    }

    private MemberUserServiceImpl service(OrderApi orderApi, SignInApi signInApi) {
        MemberUserServiceImpl service = new MemberUserServiceImpl();
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
        ReflectionTestUtils.setField(service, "signInApi", signInApi);
        MemberUserIdResolveSupport resolveSupport = mock(MemberUserIdResolveSupport.class);
        when(resolveSupport.mapCidByUserIds(any())).thenReturn(new java.util.HashMap<>());
        ReflectionTestUtils.setField(service, "memberUserIdResolveSupport", resolveSupport);
        BizEarningRecordMapper earningRecordMapper = mock(BizEarningRecordMapper.class);
        Page<vip.ql.biz.modular.investment.entity.BizEarningRecord> emptyBizPage = new Page<>(1, 10, 0);
        emptyBizPage.setRecords(List.of());
        when(earningRecordMapper.selectPage(any(), any())).thenReturn(emptyBizPage);
        when(earningRecordMapper.selectList(any())).thenReturn(List.of());
        ReflectionTestUtils.setField(service, "bizEarningRecordMapper", earningRecordMapper);
        return service;
    }
}
