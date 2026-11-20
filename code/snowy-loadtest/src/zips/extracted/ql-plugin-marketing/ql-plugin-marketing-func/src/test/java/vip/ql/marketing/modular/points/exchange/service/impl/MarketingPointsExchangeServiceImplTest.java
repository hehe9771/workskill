package vip.ql.marketing.modular.points.exchange.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.delivery.modular.freight.param.DeliveryFreightCalculateItemParam;
import vip.ql.delivery.modular.freight.service.DeliveryFreightCalculateService;
import vip.ql.delivery.modular.local.entity.DeliveryStation;
import vip.ql.delivery.modular.local.service.DeliveryStationService;
import vip.ql.marketing.modular.points.exchange.param.MarketingPointsExchangeParam;
import vip.ql.marketing.modular.points.exchange.result.MarketingPointsExchangeCreateResult;
import vip.ql.marketing.modular.points.exchange.result.MarketingPointsExchangePreviewResult;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;
import vip.ql.marketing.modular.points.product.service.MarketingPointsProductService;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.MemberPointsApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.result.MemberAddressSnapshot;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarketingPointsExchangeServiceImplTest {

    private static final Long PRODUCT_ID = 100L;
    private static final Long SKU_ID = 200L;

    @Mock
    private MarketingPointsProductService marketingPointsProductService;
    @Mock
    private MemberWalletApi memberWalletApi;
    @Mock
    private MemberPointsApi memberPointsApi;
    @Mock
    private MemberCheckoutApi memberCheckoutApi;
    @Mock
    private OrderApi orderApi;
    @Mock
    private ShopProductService shopProductService;
    @Mock
    private ShopProductSkuService shopProductSkuService;
    @Mock
    private ShopProductSkuMapper shopProductSkuMapper;
    @Mock
    private DeliveryFreightCalculateService deliveryFreightCalculateService;
    @Mock
    private DeliveryStationService deliveryStationService;

    private MarketingPointsExchangeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MarketingPointsExchangeServiceImpl();
        ReflectionTestUtils.setField(service, "marketingPointsProductService", marketingPointsProductService);
        ReflectionTestUtils.setField(service, "memberWalletApi", memberWalletApi);
        ReflectionTestUtils.setField(service, "memberPointsApi", memberPointsApi);
        ReflectionTestUtils.setField(service, "memberCheckoutApi", memberCheckoutApi);
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
        ReflectionTestUtils.setField(service, "shopProductService", shopProductService);
        ReflectionTestUtils.setField(service, "shopProductSkuService", shopProductSkuService);
        ReflectionTestUtils.setField(service, "shopProductSkuMapper", shopProductSkuMapper);
        ReflectionTestUtils.setField(service, "deliveryFreightCalculateService", deliveryFreightCalculateService);
        ReflectionTestUtils.setField(service, "deliveryStationService", deliveryStationService);
    }

    @Test
    void createLeavesBalanceAndRechargeForCashierPayment() {
        stubReady(product(12, "8.50", "3.20"), wallet(40, "20.00", "9.00"));

        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param());

        verify(memberPointsApi).debitPoints(eq(7L), eq(12), anyString(), eq(900L), anyString(), eq("900"),
                anyString(), eq(true));
        verify(memberWalletApi, never()).consumeBalanceForOrder(any());
        verify(memberWalletApi, never()).debitRechargeCredit(any());

        ArgumentCaptor<ShopOrder> order = ArgumentCaptor.forClass(ShopOrder.class);
        verify(orderApi).saveOrder(order.capture());
        assertEquals("10", order.getValue().getPayStatus());
        assertEquals("10", order.getValue().getOrderStatus());
        assertEquals(0, new BigDecimal("11.70").compareTo(order.getValue().getCashAmount()));
        assertEquals(0, new BigDecimal("11.70").compareTo(order.getValue().getPayAmount()));
        assertNull(order.getValue().getBalanceDeductAmount());
        assertNull(order.getValue().getRechargeCreditAmount());
        assertNull(order.getValue().getPayType());
        assertNull(order.getValue().getPayTime());
        assertEquals(12, order.getValue().getPointsAmount());
        assertEquals("10", result.getPayStatus());
        assertEquals("10", result.getOrderStatus());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getBalanceAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getRechargeCreditAmount()));
    }

    @Test
    void createFreeWhenAllZeroDoesNotDebit() {
        stubReady(product(0, "0", "0"), wallet(5, "1.00", "1.00"));

        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param());

        verify(memberPointsApi, never()).debitPoints(anyLong(), anyInt(), anyString(), anyLong(), anyString(),
                anyString(), anyString(), anyBoolean());
        verify(memberWalletApi, never()).consumeBalanceForOrder(any());
        verify(memberWalletApi, never()).debitRechargeCredit(any());
        ArgumentCaptor<ShopOrder> order = ArgumentCaptor.forClass(ShopOrder.class);
        verify(orderApi).saveOrder(order.capture());
        assertEquals("20", order.getValue().getPayStatus());
        assertEquals(0, order.getValue().getPointsAmount());
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getValue().getPayAmount()));
        assertEquals("20", result.getOrderStatus());
    }

    @Test
    void createRejectsWhenBalanceShort() {
        stubReady(product(0, "8.00", "0"), wallet(0, "1.00", "0"));

        RuntimeException error = assertThrows(RuntimeException.class, () -> service.create(7L, "买家", param()));
        assertEquals(true, error.getMessage().contains("余额不足"));
        verify(orderApi, never()).saveOrder(any());
    }

    @Test
    void createReferencedProductDeductsSkuStockAndWritesRealIds() {
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));

        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param());

        // 引用模式：扣商城 SKU 库存 + 已兑数，不扣积分商品自身库存
        verify(shopProductSkuMapper).deductStock(SKU_ID, 1);
        verify(marketingPointsProductService).increaseSold(9L);
        verify(marketingPointsProductService, never()).decreaseStock(anyLong());
        // 订单行落真实商城商品/SKU
        ArgumentCaptor<ShopOrderProduct> line = ArgumentCaptor.forClass(ShopOrderProduct.class);
        verify(orderApi).saveOrderProduct(line.capture());
        assertEquals(PRODUCT_ID, line.getValue().getProductId());
        assertEquals(SKU_ID, line.getValue().getSkuId());
        assertEquals("商城兑换杯", line.getValue().getProductName());
        // 应付现金=现金金额，不含充值金旧配置；余额不参与支付固定 N
        ArgumentCaptor<ShopOrder> order = ArgumentCaptor.forClass(ShopOrder.class);
        verify(orderApi).saveOrder(order.capture());
        assertEquals(0, new BigDecimal("8.50").compareTo(order.getValue().getPayAmount()));
        assertEquals("N", order.getValue().getAllowBalanceExchange());
        assertEquals("10", result.getPayStatus());
    }

    @Test
    void createReferencedWaterProductSnapshotsBarrelsForAllocation() {
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        ShopProduct product = new ShopProduct();
        product.setId(PRODUCT_ID);
        product.setProductName("溪盟山泉");
        product.setStatus("ON");
        product.setProductType("WATER");
        product.setDeliveryMode("MALL");
        when(shopProductService.getById(PRODUCT_ID)).thenReturn(product);
        ShopProductSku sku = new ShopProductSku();
        sku.setId(SKU_ID);
        sku.setProductId(PRODUCT_ID);
        sku.setSpecDesc("2桶");
        sku.setStatus("ENABLE");
        sku.setStock(10);
        sku.setBaseBarrelQty(new BigDecimal("2"));
        when(shopProductSkuService.getById(SKU_ID)).thenReturn(sku);

        service.create(7L, "买家", param());

        ArgumentCaptor<ShopOrderProduct> line = ArgumentCaptor.forClass(ShopOrderProduct.class);
        verify(orderApi).saveOrderProduct(line.capture());
        assertEquals(0, new BigDecimal("2").compareTo(line.getValue().getBaseBarrelQtySnapshot()));
        assertEquals(0, new BigDecimal("2").compareTo(line.getValue().getTotalBarrelQty()));
    }

    @Test
    void createReferencedProductSkipsCashPrecheck() {
        // 引用模式现金部分由收银台支付时校验：余额/充值金为 0 也不在下单预校验拦截
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));

        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param());

        assertEquals("10", result.getPayStatus());
        verify(orderApi).saveOrder(any(ShopOrder.class));
    }

    @Test
    void restoreOnCancelReferencedProductRestoresSkuStock() {
        ShopOrder order = new ShopOrder();
        order.setId(900L);
        order.setOrderSource("20");
        order.setUserId(7L);
        order.setPointsAmount(12);
        order.setPointsProductId(9L);
        ShopOrderProduct line = new ShopOrderProduct();
        line.setSkuId(SKU_ID);
        line.setQuantity(1);
        when(orderApi.listProductsByOrderId(900L)).thenReturn(List.of(line));

        service.restoreOnCancel(order);

        verify(memberPointsApi).creditPoints(eq(7L), eq(12), anyString(), eq(900L), nullable(String.class),
                eq("900_EXCHANGE_REFUND"), anyString());
        verify(shopProductSkuMapper).restoreStock(SKU_ID, 1);
        verify(marketingPointsProductService).decreaseSold(9L);
        verify(marketingPointsProductService, never()).increaseStock(anyLong());
    }

    @Test
    void restoreOnCancelLegacyProductRestoresOwnStock() {
        ShopOrder order = new ShopOrder();
        order.setId(900L);
        order.setOrderSource("20");
        order.setUserId(7L);
        order.setPointsAmount(12);
        order.setPointsProductId(9L);
        ShopOrderProduct line = new ShopOrderProduct();
        line.setSkuId(null);
        line.setQuantity(1);
        when(orderApi.listProductsByOrderId(900L)).thenReturn(List.of(line));

        service.restoreOnCancel(order);

        verify(memberPointsApi).creditPoints(eq(7L), eq(12), anyString(), eq(900L), nullable(String.class),
                eq("900_EXCHANGE_REFUND"), anyString());
        verify(shopProductSkuMapper, never()).restoreStock(anyLong(), anyInt());
        verify(marketingPointsProductService).increaseStock(9L);
    }

    @Test
    void createExpressDeliveryAddsFreightToPayAmount() {
        // 商城配送：运费按运费模板计费，计入应付现金
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        when(deliveryFreightCalculateService.calculateForAddress(any(MemberAddressSnapshot.class), any()))
                .thenReturn(new BigDecimal("6.00"));

        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param());

        verify(deliveryFreightCalculateService).calculateForAddress(any(MemberAddressSnapshot.class),
                argThat(items -> items.size() == 1 && items.get(0).getSkuId().equals(SKU_ID)
                        && items.get(0).getQuantity() == 1));
        ArgumentCaptor<ShopOrder> order = ArgumentCaptor.forClass(ShopOrder.class);
        verify(orderApi).saveOrder(order.capture());
        assertEquals("10", order.getValue().getDeliveryType());
        assertEquals(0, new BigDecimal("6.00").compareTo(order.getValue().getFreightAmount()));
        assertEquals(0, new BigDecimal("14.50").compareTo(order.getValue().getPayAmount()));
        assertEquals(0, new BigDecimal("14.50").compareTo(result.getPayAmount()));
        assertEquals("10", result.getPayStatus());
    }

    @Test
    void createLocalDeliveryUsesStationAndZeroFreight() {
        // 同城配送：站点履约免运费，订单落配送站快照
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        stubReferencedDeliveryMode("MALL,STORE_EXPRESS");
        DeliveryStation station = new DeliveryStation();
        station.setId(300L);
        station.setStationName("西湖配送站");
        station.setServiceCenterName("西湖服务中心");
        when(deliveryStationService.queryEntity(300L)).thenReturn(station);

        MarketingPointsExchangeParam param = param();
        param.setDeliveryType("50");
        param.setStationId(300L);
        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param);

        verify(deliveryStationService).assertClientOrderable(station);
        verify(deliveryFreightCalculateService, never()).calculateForAddress(any(MemberAddressSnapshot.class), any());
        ArgumentCaptor<ShopOrder> order = ArgumentCaptor.forClass(ShopOrder.class);
        verify(orderApi).saveOrder(order.capture());
        assertEquals("50", order.getValue().getDeliveryType());
        assertEquals(300L, order.getValue().getStationId());
        assertEquals("西湖配送站", order.getValue().getStationName());
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getValue().getFreightAmount()));
        assertEquals(0, new BigDecimal("8.50").compareTo(result.getPayAmount()));
    }

    @Test
    void createRejectsUnsupportedDeliveryType() {
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));

        MarketingPointsExchangeParam param = param();
        param.setDeliveryType("20");
        CommonException error = assertThrows(CommonException.class, () -> service.create(7L, "买家", param));
        assertEquals(true, error.getMessage().contains("仅支持商城配送或同城配送"));
        verify(orderApi, never()).saveOrder(any(ShopOrder.class));
    }

    @Test
    void createZeroPayReferencedProductTriggersPostPayProcess() {
        // 纯积分0元单不走支付回调：下单后主动触发支付后置链路（配送单生成/分佣）
        stubReady(referencedProduct(12, "0"), wallet(40, "0.00", "0.00"));

        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param());

        assertEquals("20", result.getPayStatus());
        ArgumentCaptor<ShopOrder> order = ArgumentCaptor.forClass(ShopOrder.class);
        verify(orderApi).saveOrder(order.capture());
        assertEquals("10", order.getValue().getPayBizStatus());
        verify(orderApi).onPaySuccessByOutTradeNo(eq(order.getValue().getOrderNo()), any());
    }

    @Test
    void createRejectsExpressWhenProductLocalOnly() {
        // 商品仅配置同城配送时，不允许按快递（商城配送）兑换
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        stubReferencedDeliveryMode("STORE_EXPRESS");

        MarketingPointsExchangeParam param = param();
        param.setDeliveryType("10");
        CommonException error = assertThrows(CommonException.class, () -> service.create(7L, "买家", param));
        assertEquals(true, error.getMessage().contains("该商品不支持商城配送"));
        verify(orderApi, never()).saveOrder(any(ShopOrder.class));
    }

    @Test
    void createDefaultsToLocalWhenProductLocalOnly() {
        // 仅同城配送的商品不传配送方式时默认同城，不再默认成快递
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        stubReferencedDeliveryMode("STORE_EXPRESS");
        DeliveryStation station = new DeliveryStation();
        station.setId(300L);
        station.setStationName("西湖配送站");
        station.setServiceCenterName("西湖服务中心");
        when(deliveryStationService.queryEntity(300L)).thenReturn(station);

        MarketingPointsExchangeParam param = param();
        param.setStationId(300L);
        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param);

        ArgumentCaptor<ShopOrder> order = ArgumentCaptor.forClass(ShopOrder.class);
        verify(orderApi).saveOrder(order.capture());
        assertEquals("50", order.getValue().getDeliveryType());
        assertEquals(300L, order.getValue().getStationId());
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getValue().getFreightAmount()));
        assertEquals(0, new BigDecimal("8.50").compareTo(result.getPayAmount()));
    }

    @Test
    void createRejectsLocalWhenProductMallOnly() {
        // 商品仅配置商城配送时，同城配送不允许
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        stubReferencedDeliveryMode("MALL");

        MarketingPointsExchangeParam param = param();
        param.setDeliveryType("50");
        CommonException error = assertThrows(CommonException.class, () -> service.create(7L, "买家", param));
        assertEquals(true, error.getMessage().contains("该商品不支持同城配送"));
        verify(orderApi, never()).saveOrder(any(ShopOrder.class));
    }

    @Test
    void createRejectsProductWithoutExchangeDeliveryMode() {
        // 商品仅配置可补库存配送等非商城/同城方式时，兑换视为配置异常
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        stubReferencedDeliveryMode("CLOUD_STOCK");

        CommonException error = assertThrows(CommonException.class, () -> service.create(7L, "买家", param()));
        assertEquals(true, error.getMessage().contains("积分兑换仅支持商城配送或同城配送的商品"));
        verify(orderApi, never()).saveOrder(any(ShopOrder.class));
    }

    @Test
    void previewExposesProductDeliveryMode() {
        // 预览透出商品配置的配送方式，C 端据此渲染可选配送项
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));

        MarketingPointsExchangePreviewResult result = service.preview(7L, param());

        assertEquals("MALL", result.getDeliveryMode());
    }

    @Test
    void createDefaultsToLocalWhenBothModesConfigured() {
        // 商城+同城都配置时默认同城（站点履约免运费）
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        stubReferencedDeliveryMode("MALL,STORE_EXPRESS");
        DeliveryStation station = new DeliveryStation();
        station.setId(300L);
        station.setStationName("西湖配送站");
        station.setServiceCenterName("西湖服务中心");
        when(deliveryStationService.queryEntity(300L)).thenReturn(station);

        MarketingPointsExchangeParam param = param();
        param.setStationId(300L);
        MarketingPointsExchangeCreateResult result = service.create(7L, "买家", param);

        ArgumentCaptor<ShopOrder> order = ArgumentCaptor.forClass(ShopOrder.class);
        verify(orderApi).saveOrder(order.capture());
        assertEquals("50", order.getValue().getDeliveryType());
        assertEquals(300L, order.getValue().getStationId());
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getValue().getFreightAmount()));
        assertEquals(0, new BigDecimal("8.50").compareTo(result.getPayAmount()));
    }

    @Test
    void previewWithoutStationDoesNotBlockLocalDefault() {
        // 同城-only 商品首次预览（未传配送方式/站点）可正常返回，选站由下单时校验
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        stubReferencedDeliveryMode("STORE_EXPRESS");

        MarketingPointsExchangePreviewResult result = service.preview(7L, param());

        assertEquals("STORE_EXPRESS", result.getDeliveryMode());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getFreightAmount()));
    }

    @Test
    void createLocalWithoutStationRejected() {
        // 下单同城配送仍必须选配送站
        stubReady(referencedProduct(12, "8.50"), wallet(40, "0.00", "0.00"));
        stubReferencedDeliveryMode("STORE_EXPRESS");

        CommonException error = assertThrows(CommonException.class, () -> service.create(7L, "买家", param()));

        assertEquals(true, error.getMessage().contains("同城配送必须选择配送站"));
        verify(orderApi, never()).saveOrder(any(ShopOrder.class));
    }

    private void stubReady(MarketingPointsProduct product, MemberWalletSnapshot wallet) {
        lenient().when(marketingPointsProductService.queryEntity(9L)).thenReturn(product);
        lenient().when(marketingPointsProductService.decreaseStock(9L)).thenReturn(1);
        lenient().when(orderApi.countActivePointsExchangeOrders(7L, 9L)).thenReturn(0L);
        lenient().when(orderApi.nextOrderSerialId()).thenReturn(900L, 901L, 902L);
        lenient().when(memberCheckoutApi.canPointsExchange(7L)).thenReturn(true);
        lenient().when(memberCheckoutApi.getAddress(3L)).thenReturn(address());
        lenient().when(memberWalletApi.getSnapshot(7L)).thenReturn(wallet);
        if (product.getProductId() != null) {
            // 引用模式：打桩商城商品/SKU、SKU 库存原子扣减与默认免运费
            ShopProduct shopProduct = new ShopProduct();
            shopProduct.setId(PRODUCT_ID);
            shopProduct.setProductName("商城兑换杯");
            shopProduct.setMainImage("https://img/shop.png");
            shopProduct.setStatus("ON");
            shopProduct.setDeliveryMode("MALL");
            lenient().when(shopProductService.getById(PRODUCT_ID)).thenReturn(shopProduct);
            ShopProductSku sku = new ShopProductSku();
            sku.setId(SKU_ID);
            sku.setProductId(PRODUCT_ID);
            sku.setSpecDesc("标准装");
            sku.setStatus("ENABLE");
            sku.setStock(10);
            lenient().when(shopProductSkuService.getById(SKU_ID)).thenReturn(sku);
            lenient().when(shopProductSkuMapper.deductStock(SKU_ID, 1)).thenReturn(1);
            lenient().when(deliveryFreightCalculateService.calculateForAddress(any(MemberAddressSnapshot.class), any()))
                    .thenReturn(BigDecimal.ZERO);
        }
    }

    /** 覆盖引用商城商品的配送方式配置，用于验证配送方式按商品配置收敛。 */
    private void stubReferencedDeliveryMode(String deliveryMode) {
        ShopProduct shopProduct = new ShopProduct();
        shopProduct.setId(PRODUCT_ID);
        shopProduct.setProductName("商城兑换杯");
        shopProduct.setMainImage("https://img/shop.png");
        shopProduct.setStatus("ON");
        shopProduct.setDeliveryMode(deliveryMode);
        lenient().when(shopProductService.getById(PRODUCT_ID)).thenReturn(shopProduct);
    }

    private static MarketingPointsExchangeParam param() {
        MarketingPointsExchangeParam param = new MarketingPointsExchangeParam();
        param.setPointsProductId(9L);
        param.setAddressId(3L);
        return param;
    }

    private static MarketingPointsProduct product(int points, String balance, String recharge) {
        MarketingPointsProduct product = new MarketingPointsProduct();
        product.setId(9L);
        product.setProductName("兑换杯");
        product.setMainImage("https://img/a.png");
        product.setListingStatus("ON");
        product.setStock(4);
        product.setLimitPerUser(0);
        product.setExchangePoints(points);
        product.setExchangeAmount(new BigDecimal(balance));
        product.setRechargeCreditAmount(new BigDecimal(recharge));
        return product;
    }

    /** 引用模式积分商品：绑定商城商品/SKU，exchangeAmount 为现金金额（充值金/渠道组合支付） */
    private static MarketingPointsProduct referencedProduct(int points, String cash) {
        MarketingPointsProduct product = new MarketingPointsProduct();
        product.setId(9L);
        product.setProductId(PRODUCT_ID);
        product.setSkuId(SKU_ID);
        product.setListingStatus("ON");
        product.setLimitPerUser(0);
        product.setExchangePoints(points);
        product.setExchangeAmount(new BigDecimal(cash));
        return product;
    }

    private static MemberWalletSnapshot wallet(int points, String balance, String recharge) {
        MemberWalletSnapshot wallet = new MemberWalletSnapshot();
        wallet.setPoints(points);
        wallet.setBalance(new BigDecimal(balance));
        wallet.setRechargeCredit(new BigDecimal(recharge));
        return wallet;
    }

    private static MemberAddressSnapshot address() {
        MemberAddressSnapshot address = new MemberAddressSnapshot();
        address.setId(3L);
        address.setUserId(7L);
        address.setReceiverName("张三");
        address.setReceiverPhone("13800000000");
        address.setProvince("浙江省");
        address.setCity("杭州市");
        address.setDistrict("西湖区");
        address.setDetailAddress("文三路");
        return address;
    }
}
