package vip.ql.shop.modular.product.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopCloudMinSkuCatalogServiceImplTest {

    private ShopProductMapper productMapper;
    private ShopProductSkuMapper skuMapper;
    private ShopCloudMinSkuCatalogServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                ShopProduct.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                ShopProductSku.class);

        productMapper = mock(ShopProductMapper.class);
        skuMapper = mock(ShopProductSkuMapper.class);
        service = new ShopCloudMinSkuCatalogServiceImpl();
        ReflectionTestUtils.setField(service, "productMapper", productMapper);
        ReflectionTestUtils.setField(service, "skuMapper", skuMapper);
    }

    @Test
    void listCloudMinSkuProducts_filtersByAllowCloudAndMinSkuFlag() {
        ShopProduct p1 = product(4003L, "Y", "ON");
        ShopProduct p2 = product(4004L, "Y", "ON");
        when(productMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(p1, p2));

        // skuMapper query already filters bundleComponentEnabled=Y; p2 has only N SKUs in DB
        ShopProductSku skuP1 = sku(6004L, 4003L, "Y");
        when(skuMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(skuP1));

        List<ShopProduct> list = service.listCloudMinSkuProducts();

        assertEquals(1, list.size());
        assertEquals(4003L, list.get(0).getId());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaQueryWrapper<ShopProduct>> productCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(productMapper).selectList(productCaptor.capture());
        LambdaQueryWrapper<ShopProduct> productQuery = productCaptor.getValue();
        String productSql = productQuery.getSqlSegment();
        assertTrue(productSql.contains("allow_cloud_stock ="), () -> "product query eq: " + productSql);
        assertTrue(productSql.contains("status ="), () -> "product query eq: " + productSql);
        Collection<Object> productParams = productQuery.getParamNameValuePairs().values();
        assertTrue(productParams.contains("Y"), () -> "product query binds allowCloudStock=Y: " + productParams);
        assertTrue(productParams.contains("ON"), () -> "product query binds status=ON: " + productParams);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaQueryWrapper<ShopProductSku>> skuCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(skuMapper).selectList(skuCaptor.capture());
        LambdaQueryWrapper<ShopProductSku> skuQuery = skuCaptor.getValue();
        String skuSql = skuQuery.getSqlSegment();
        assertTrue(skuSql.contains("product_id"), () -> "sku query: " + skuSql);
        assertTrue(skuSql.toLowerCase().contains("product_id in"), () -> "sku query in: " + skuSql);
        assertTrue(skuSql.contains("bundle_component_enabled ="),
                () -> "sku query eq bundleComponentEnabled: " + skuSql);
        Collection<Object> skuParams = skuQuery.getParamNameValuePairs().values();
        assertTrue(skuParams.contains("Y"), () -> "sku query binds bundleComponentEnabled=Y: " + skuParams);
        assertTrue(skuParams.contains(4003L), () -> "sku query binds candidate productIds: " + skuParams);
        assertTrue(skuParams.contains(4004L), () -> "sku query binds candidate productIds: " + skuParams);
    }

    private static ShopProduct product(Long id, String allowCloudStock, String status) {
        ShopProduct product = new ShopProduct();
        product.setId(id);
        product.setAllowCloudStock(allowCloudStock);
        product.setStatus(status);
        return product;
    }

    private static ShopProductSku sku(Long id, Long productId, String bundleComponentEnabled) {
        ShopProductSku sku = new ShopProductSku();
        sku.setId(id);
        sku.setProductId(productId);
        sku.setBundleComponentEnabled(bundleComponentEnabled);
        return sku;
    }
}
