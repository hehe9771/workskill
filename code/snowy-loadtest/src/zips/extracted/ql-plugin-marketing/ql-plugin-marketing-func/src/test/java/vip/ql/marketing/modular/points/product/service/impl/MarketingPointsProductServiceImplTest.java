/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductEditParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductIdParam;
import vip.ql.order.api.OrderApi;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 积分商品现金金额配置的编辑、删除门禁测试（引用商城商品模式）：
 * 有未支付兑换单时禁止改现金金额和删除商品。
 *
 * @author lyq
 */
class MarketingPointsProductServiceImplTest {

    private static final Long PRODUCT_ID = 100L;
    private static final Long SKU_ID = 200L;

    private MarketingPointsProductServiceImpl service;
    private OrderApi orderApi;
    private ShopProductService shopProductService;
    private ShopProductSkuService shopProductSkuService;

    @BeforeEach
    void setUp() {
        service = Mockito.spy(new MarketingPointsProductServiceImpl());
        orderApi = mock(OrderApi.class);
        shopProductService = mock(ShopProductService.class);
        shopProductSkuService = mock(ShopProductSkuService.class);
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
        ReflectionTestUtils.setField(service, "shopProductService", shopProductService);
        ReflectionTestUtils.setField(service, "shopProductSkuService", shopProductSkuService);
        when(shopProductService.getById(PRODUCT_ID)).thenReturn(shopProduct());
        when(shopProductSkuService.getById(SKU_ID)).thenReturn(sku());
    }

    private ShopProduct shopProduct() {
        ShopProduct product = new ShopProduct();
        product.setId(PRODUCT_ID);
        product.setProductName("红包商品");
        product.setMainImage("product.png");
        product.setStatus("ON");
        return product;
    }

    private ShopProductSku sku() {
        ShopProductSku sku = new ShopProductSku();
        sku.setId(SKU_ID);
        sku.setProductId(PRODUCT_ID);
        sku.setSpecDesc("标准装");
        sku.setStatus("ENABLE");
        sku.setMainImage("sku.png");
        sku.setStock(50);
        return sku;
    }

    private MarketingPointsProduct existing() {
        MarketingPointsProduct existing = new MarketingPointsProduct();
        existing.setId(1L);
        existing.setProductId(PRODUCT_ID);
        existing.setSkuId(SKU_ID);
        existing.setProductName("红包商品");
        existing.setExchangeAmount(new BigDecimal("30"));
        return existing;
    }

    private MarketingPointsProductEditParam editParam(String cashAmount) {
        MarketingPointsProductEditParam param = new MarketingPointsProductEditParam();
        param.setId(1L);
        param.setProductId(PRODUCT_ID);
        param.setSkuId(SKU_ID);
        param.setExchangePoints(5);
        param.setLimitPerUser(1);
        param.setListingStatus("OFF");
        param.setExchangeAmount(cashAmount == null ? null : new BigDecimal(cashAmount));
        return param;
    }

    @Test
    void editBlocksCashAmountChangeWhenUnpaidOrderExists() {
        doReturn(existing()).when(service).queryEntity(1L);
        when(orderApi.countUnpaidPointsExchangeOrders(1L)).thenReturn(2L);

        CommonException ex = assertThrows(CommonException.class, () -> service.edit(editParam("35")));

        assertEquals("积分商品「红包商品」存在 2 笔未支付的兑换单，不能改现金金额或删除", ex.getMessage());
        verify(service, never()).updateById(any(MarketingPointsProduct.class));
    }

    @Test
    void editAllowsUnchangedAmountsWithUnpaidOrders() {
        doReturn(existing()).when(service).queryEntity(1L);
        doReturn(true).when(service).updateById(any(MarketingPointsProduct.class));
        // compareTo 口径：30 与 30.00 视为未变化
        MarketingPointsProductEditParam param = editParam("30.00");

        assertDoesNotThrow(() -> service.edit(param));
        verify(orderApi, never()).countUnpaidPointsExchangeOrders(any());
    }

    @Test
    void deleteBlocksWhenUnpaidOrderExists() {
        doReturn(existing()).when(service).queryEntity(1L);
        when(orderApi.countUnpaidPointsExchangeOrders(1L)).thenReturn(1L);
        MarketingPointsProductIdParam idParam = new MarketingPointsProductIdParam();
        idParam.setId(1L);

        assertThrows(CommonException.class, () -> service.delete(List.of(idParam)));
        verify(service, never()).removeByIds(any());
    }

    @Test
    void editRejectsMissingReference() {
        doReturn(existing()).when(service).queryEntity(1L);
        MarketingPointsProductEditParam param = editParam("30");
        param.setProductId(null);

        assertThrows(CommonException.class, () -> service.edit(param));
    }

    @Test
    void editRejectsSkuOfOtherProduct() {
        doReturn(existing()).when(service).queryEntity(1L);
        ShopProductSku foreign = sku();
        foreign.setProductId(999L);
        when(shopProductSkuService.getById(SKU_ID)).thenReturn(foreign);

        assertThrows(CommonException.class, () -> service.edit(editParam("30")));
    }
}
