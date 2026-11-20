package vip.ql.member.modular.cart.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.cart.entity.MemberUserCart;
import vip.ql.member.modular.cart.param.MemberUserCartAddParam;
import vip.ql.member.modular.cart.param.MemberUserCartEditParam;
import vip.ql.member.modular.cart.result.MemberUserCartCheckoutResult;
import vip.ql.member.modular.cart.support.MemberCartLineRules;
import vip.ql.order.api.OrderApi;
import vip.ql.order.api.param.ShopProductAccessLine;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;

import java.util.Collection;
import java.util.List;
import org.mockito.ArgumentMatchers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberUserCartServiceImplTest {

    private static final Long USER_ID = 1001L;
    private static final Long PRODUCT_ID = 1L;
    private static final Long OTHER_PRODUCT_ID = 99L;
    private static final Long SKU_ID = 2L;

    private ShopProductSkuMapper skuMapper;
    private ShopProductMapper productMapper;
    private OrderApi orderApi;
    private MemberUserCartServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberUserCart.class);
        skuMapper = mock(ShopProductSkuMapper.class);
        productMapper = mock(ShopProductMapper.class);
        orderApi = mock(OrderApi.class);
        service = org.mockito.Mockito.spy(new MemberUserCartServiceImpl());
        ReflectionTestUtils.setField(service, "shopProductSkuMapper", skuMapper);
        ReflectionTestUtils.setField(service, "shopProductMapper", productMapper);
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
    }

    @Test
    void addRejectsNonPositiveQuantityBeforeQueryingSku() {
        MemberUserCartAddParam param = param(PRODUCT_ID, SKU_ID, 0);

        assertThrows(CommonException.class, () -> service.add(USER_ID, param));
        verify(skuMapper, never()).selectById(SKU_ID);
    }

    @Test
    void addRejectsDisabledSku() {
        ShopProductSku sku = sku(PRODUCT_ID, "DISABLE");
        when(skuMapper.selectById(SKU_ID)).thenReturn(sku);

        assertThrows(CommonException.class,
                () -> service.add(USER_ID, param(PRODUCT_ID, SKU_ID, 1)));
        verify(productMapper, never()).selectById(PRODUCT_ID);
    }

    @Test
    void addRejectsOfflineProduct() {
        when(skuMapper.selectById(SKU_ID)).thenReturn(sku(PRODUCT_ID, "ENABLE"));
        ShopProduct product = new ShopProduct();
        product.setId(PRODUCT_ID);
        product.setStatus("OFF");
        when(productMapper.selectById(PRODUCT_ID)).thenReturn(product);

        assertThrows(CommonException.class,
                () -> service.add(USER_ID, param(PRODUCT_ID, SKU_ID, 1)));
    }

    @Test
    void addRejectsClientProductThatDoesNotOwnSku() {
        when(skuMapper.selectById(SKU_ID)).thenReturn(sku(OTHER_PRODUCT_ID, "ON"));
        ShopProduct product = new ShopProduct();
        product.setId(OTHER_PRODUCT_ID);
        product.setStatus("ON");
        when(productMapper.selectById(OTHER_PRODUCT_ID)).thenReturn(product);

        assertThrows(CommonException.class,
                () -> service.add(USER_ID, param(PRODUCT_ID, SKU_ID, 1)));
    }

    @Test
    void addAssertsBuyGateWithNewAndExistingProductIds() {
        stubEnabledSkuAndProduct();
        MemberUserCart existing = new MemberUserCart();
        existing.setProductId(OTHER_PRODUCT_ID);
        existing.setQuantity(1);
        org.mockito.Mockito.doReturn(List.of(existing)).when(service).list(any(Wrapper.class));
        org.mockito.Mockito.doReturn(null).when(service).getOne(any(), anyBoolean());
        org.mockito.Mockito.doReturn(true).when(service).save(any());

        MemberUserCartAddParam param = new MemberUserCartAddParam();
        param.setProductId(PRODUCT_ID);
        param.setSkuId(SKU_ID);
        param.setQuantity(1);
        service.add(USER_ID, param);

        ArgumentCaptor<Collection<Long>> ids = ArgumentCaptor.forClass(Collection.class);
        verify(orderApi).assertBuyGate(eq(USER_ID), ids.capture());
        assertTrue(ids.getValue().contains(PRODUCT_ID));
        assertTrue(ids.getValue().contains(OTHER_PRODUCT_ID));
        verify(service).save(any());
    }

    @Test
    void addSameSkuIncrementSkipsBuyGateButAssertsQtyAndAudience() {
        stubEnabledSkuAndProduct();
        MemberUserCart exist = new MemberUserCart();
        exist.setId(10L);
        exist.setUserId(USER_ID);
        exist.setSkuId(SKU_ID);
        exist.setProductId(PRODUCT_ID);
        exist.setQuantity(2);
        org.mockito.Mockito.doReturn(exist).when(service).getOne(any(), anyBoolean());
        org.mockito.Mockito.doReturn(List.of(exist)).when(service).list(any(Wrapper.class));
        org.mockito.Mockito.doReturn(true).when(service).updateById(any());

        service.add(USER_ID, param(PRODUCT_ID, SKU_ID, 3));

        verify(orderApi, never()).assertBuyGate(any(), any());
        verify(orderApi).assertBuyQtyAndAudience(eq(USER_ID), ArgumentMatchers.anyList());
        verify(service, never()).save(any());
        verify(service).updateById(org.mockito.ArgumentMatchers.argThat(
                c -> c.getQuantity() == 5 && PRODUCT_ID.equals(c.getProductId())));
    }

    @Test
    void editRejectsQuantityBelowMinPurchase() {
        stubEnabledSkuAndProduct();
        MemberUserCart cart = new MemberUserCart();
        cart.setId(10L);
        cart.setUserId(USER_ID);
        cart.setSkuId(SKU_ID);
        cart.setProductId(PRODUCT_ID);
        cart.setQuantity(3);
        org.mockito.Mockito.doReturn(cart).when(service).getById(10L);
        org.mockito.Mockito.doReturn(List.of(cart)).when(service).list(any(Wrapper.class));
        org.mockito.Mockito.doThrow(new CommonException("本商品每次至少购买3件"))
                .when(orderApi).assertBuyQtyAndAudience(eq(USER_ID), any());

        MemberUserCartEditParam editParam = new MemberUserCartEditParam();
        editParam.setId(10L);
        editParam.setQuantity(2);
        CommonException ex = assertThrows(CommonException.class, () -> service.edit(USER_ID, editParam));
        assertEquals("本商品每次至少购买3件", ex.getMessage());
        verify(service, never()).updateById(any());
    }

    @Test
    void addLiftsQuantityToMinBuyQty() {
        ShopProduct product = stubEnabledSkuAndProduct();
        product.setMinBuyQty(2);
        org.mockito.Mockito.doReturn(List.of()).when(service).list(any(Wrapper.class));
        org.mockito.Mockito.doReturn(null).when(service).getOne(any(), anyBoolean());
        org.mockito.Mockito.doReturn(true).when(service).save(any());

        service.add(USER_ID, param(PRODUCT_ID, SKU_ID, 1));

        verify(service).save(org.mockito.ArgumentMatchers.argThat(cart -> cart.getQuantity() == 2));
        verify(orderApi).assertBuyQtyAndAudience(eq(USER_ID), ArgumentMatchers.argThat(lines ->
                lines != null && lines.size() == 1 && lines.get(0).getQuantity() == 2));
    }

    @Test
    void addKeepsOneStepWhenCartAlreadyMeetsMin() {
        ShopProduct product = stubEnabledSkuAndProduct();
        product.setMinBuyQty(2);
        MemberUserCart exist = new MemberUserCart();
        exist.setId(10L);
        exist.setUserId(USER_ID);
        exist.setSkuId(SKU_ID);
        exist.setProductId(PRODUCT_ID);
        exist.setQuantity(2);
        org.mockito.Mockito.doReturn(exist).when(service).getOne(any(), anyBoolean());
        org.mockito.Mockito.doReturn(List.of(exist)).when(service).list(any(Wrapper.class));
        org.mockito.Mockito.doReturn(true).when(service).updateById(any());

        service.add(USER_ID, param(PRODUCT_ID, SKU_ID, 1));

        verify(service).updateById(org.mockito.ArgumentMatchers.argThat(cart -> cart.getQuantity() == 3));
    }

    @Test
    void addRejectsWhenStockCannotCoverMinBuyQty() {
        ShopProductSku shortSku = sku(PRODUCT_ID, "ENABLE");
        shortSku.setStock(1);
        when(skuMapper.selectById(SKU_ID)).thenReturn(shortSku);
        ShopProduct product = new ShopProduct();
        product.setId(PRODUCT_ID);
        product.setStatus("ON");
        product.setMinBuyQty(2);
        when(productMapper.selectById(PRODUCT_ID)).thenReturn(product);
        when(orderApi.resolvePurchaseScene(USER_ID, PRODUCT_ID)).thenReturn("STANDARD");
        org.mockito.Mockito.doReturn(List.of()).when(service).list(any(Wrapper.class));
        org.mockito.Mockito.doReturn(null).when(service).getOne(any(), anyBoolean());

        CommonException ex = assertThrows(CommonException.class,
                () -> service.add(USER_ID, param(PRODUCT_ID, SKU_ID, 1)));
        assertEquals("商品库存不足", ex.getMessage());
        verify(service, never()).save(any());
    }

    @Test
    void editRejectsLineBelowMinBeforeCallingOrder() {
        ShopProduct product = stubEnabledSkuAndProduct();
        product.setMinBuyQty(2);
        MemberUserCart cart = new MemberUserCart();
        cart.setId(10L);
        cart.setUserId(USER_ID);
        cart.setSkuId(SKU_ID);
        cart.setProductId(PRODUCT_ID);
        cart.setQuantity(2);
        org.mockito.Mockito.doReturn(cart).when(service).getById(10L);
        org.mockito.Mockito.doReturn(List.of(cart)).when(service).list(any(Wrapper.class));

        MemberUserCartEditParam editParam = new MemberUserCartEditParam();
        editParam.setId(10L);
        editParam.setQuantity(1);
        CommonException ex = assertThrows(CommonException.class, () -> service.edit(USER_ID, editParam));
        assertEquals("本商品每次至少购买2件", ex.getMessage());
        verify(orderApi, never()).assertBuyQtyAndAudience(any(), any());
        verify(service, never()).updateById(any());
    }

    @Test
    void addRejectsFirstExperienceScene() {
        stubEnabledSkuAndProduct();
        when(orderApi.resolvePurchaseScene(USER_ID, PRODUCT_ID)).thenReturn("FIRST");

        CommonException ex = assertThrows(CommonException.class,
                () -> service.add(USER_ID, param(PRODUCT_ID, SKU_ID, 1)));
        assertEquals("首单体验商品请直接购买", ex.getMessage());
        verify(service, never()).save(any());
        verify(service, never()).updateById(any());
    }

    @Test
    void editRejectsFirstExperienceScene() {
        stubEnabledSkuAndProduct();
        when(orderApi.resolvePurchaseScene(USER_ID, PRODUCT_ID)).thenReturn("FIRST");
        MemberUserCart cart = new MemberUserCart();
        cart.setId(10L);
        cart.setUserId(USER_ID);
        cart.setSkuId(SKU_ID);
        cart.setProductId(PRODUCT_ID);
        cart.setQuantity(1);
        org.mockito.Mockito.doReturn(cart).when(service).getById(10L);

        MemberUserCartEditParam editParam = new MemberUserCartEditParam();
        editParam.setId(10L);
        editParam.setQuantity(2);
        CommonException ex = assertThrows(CommonException.class, () -> service.edit(USER_ID, editParam));
        assertEquals("首单体验商品请直接购买", ex.getMessage());
        verify(service, never()).updateById(any());
    }

    @Test
    void listByUserKeepsRowWhenSkuIsMissing() {
        ShopProduct product = new ShopProduct();
        product.setId(PRODUCT_ID);
        product.setStatus("ON");
        product.setProductName("水");
        product.setMinBuyQty(2);
        product.setProductForm("SINGLE");
        product.setSupplierId(11L);
        when(productMapper.selectById(PRODUCT_ID)).thenReturn(product);
        when(skuMapper.selectById(SKU_ID)).thenReturn(null);
        when(orderApi.resolvePurchaseScene(USER_ID, PRODUCT_ID)).thenReturn("STANDARD");

        MemberUserCart row = new MemberUserCart();
        row.setId(10L);
        row.setUserId(USER_ID);
        row.setProductId(PRODUCT_ID);
        row.setSkuId(SKU_ID);
        row.setQuantity(1);
        org.mockito.Mockito.doReturn(List.of(row)).when(service).list(any(Wrapper.class));

        List<MemberUserCart> result = service.listByUser(USER_ID);

        assertEquals(1, result.size());
        assertEquals(row, result.get(0));
        assertEquals("SKU_DISABLED", result.get(0).getInvalidReason());
        assertEquals(2, result.get(0).getMinBuyQty());
        verify(orderApi, never()).resolveUnitPrice(any(), any(), any());
    }

    @Test
    void checkoutFailsWhenSelectedLineIsOffShelf() {
        MemberUserCart line = new MemberUserCart();
        line.setId(10L);
        line.setProductName("桶装水");
        line.setInvalidReason(MemberCartLineRules.OFF_SHELF);
        line.setInvalidMessage("「桶装水」已下架，无法结算");
        org.mockito.Mockito.doReturn(List.of(line)).when(service).listByUser(USER_ID);

        MemberUserCartCheckoutResult result = service.checkout(USER_ID, List.of(10L));
        assertFalse(result.isOk());
        assertEquals("「桶装水」已下架，无法结算", result.getLines().get(0).getInvalidMessage());
    }

    @Test
    void addPropagatesBuyGateErrorAndDoesNotSave() {
        stubEnabledSkuAndProduct();
        org.mockito.Mockito.doReturn(List.of()).when(service).list(any(Wrapper.class));
        org.mockito.Mockito.doReturn(null).when(service).getOne(any(), anyBoolean());
        org.mockito.Mockito.doThrow(new CommonException("请先购买并确认收货：体验套餐"))
                .when(orderApi).assertBuyGate(eq(USER_ID), any());

        MemberUserCartAddParam param = new MemberUserCartAddParam();
        param.setProductId(PRODUCT_ID);
        param.setSkuId(SKU_ID);
        param.setQuantity(1);
        CommonException ex = assertThrows(CommonException.class, () -> service.add(USER_ID, param));
        assertEquals("请先购买并确认收货：体验套餐", ex.getMessage());
        verify(service, never()).save(any());
    }

    private ShopProduct stubEnabledSkuAndProduct() {
        when(skuMapper.selectById(SKU_ID)).thenReturn(sku(PRODUCT_ID, "ENABLE"));
        ShopProduct product = new ShopProduct();
        product.setId(PRODUCT_ID);
        product.setStatus("ON");
        when(productMapper.selectById(PRODUCT_ID)).thenReturn(product);
        when(orderApi.resolvePurchaseScene(USER_ID, PRODUCT_ID)).thenReturn("STANDARD");
        return product;
    }

    private static MemberUserCartAddParam param(Long productId, Long skuId, int quantity) {
        MemberUserCartAddParam param = new MemberUserCartAddParam();
        param.setProductId(productId);
        param.setSkuId(skuId);
        param.setQuantity(quantity);
        return param;
    }

    private static ShopProductSku sku(Long productId, String status) {
        ShopProductSku sku = new ShopProductSku();
        sku.setId(SKU_ID);
        sku.setProductId(productId);
        sku.setStatus(status);
        sku.setStock(10);
        return sku;
    }
}
