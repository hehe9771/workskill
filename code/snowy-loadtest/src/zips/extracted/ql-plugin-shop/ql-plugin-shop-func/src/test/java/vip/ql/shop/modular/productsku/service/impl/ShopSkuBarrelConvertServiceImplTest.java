package vip.ql.shop.modular.productsku.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.productbundle.entity.ShopProductBundleItem;
import vip.ql.shop.modular.productbundle.mapper.ShopProductBundleItemMapper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;
import vip.ql.shop.modular.productsku.result.ShopInventoryUnit;
import vip.ql.shop.modular.productsku.result.ShopStandardSkuDisplay;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings({"rawtypes", "unchecked"})
class ShopSkuBarrelConvertServiceImplTest {

    private ShopProductMapper productMapper;
    private ShopProductSkuMapper skuMapper;
    private ShopProductBundleItemMapper bundleItemMapper;
    private ShopSkuBarrelConvertServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), ShopProduct.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), ShopProductSku.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), ShopProductBundleItem.class);
        productMapper = mock(ShopProductMapper.class);
        skuMapper = mock(ShopProductSkuMapper.class);
        bundleItemMapper = mock(ShopProductBundleItemMapper.class);
        service = new ShopSkuBarrelConvertServiceImpl();
        ReflectionTestUtils.setField(service, "shopProductMapper", productMapper);
        ReflectionTestUtils.setField(service, "shopProductSkuMapper", skuMapper);
        ReflectionTestUtils.setField(service, "bundleItemMapper", bundleItemMapper);
    }

    @Test
    void bundleDisplaysAsItsMinSku() {
        ShopProductBundleItem item = bundleItem(11L, 21L);
        item.setComponentQuantity(2);
        when(bundleItemMapper.selectList(any(Wrapper.class))).thenReturn(List.of(item));
        when(skuMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                sku(21L, 31L, "B001", "桶", "Y", "Y"),
                sku(12L, 11L, "PKG", "件", "N", "Y")));
        when(productMapper.selectList(any(Wrapper.class))).thenReturn(List.of(product(31L, "标准桶一桶")));

        ShopStandardSkuDisplay display = service.resolveStandardSkuDisplay(List.of(11L)).get(11L);

        assertEquals("标准桶一桶", display.getProductName());
        assertEquals("B001", display.getSkuCode());
        assertEquals("桶", display.getSaleUnit());
        assertEquals(31L, display.getStockProductId());
        assertEquals(2, display.getQuantityFactor());
    }

    @Test
    void ownProductPrefersMinSkuOverDefaultSku() {
        when(bundleItemMapper.selectList(any(Wrapper.class))).thenReturn(List.of());
        when(skuMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                sku(1L, 8L, "OLD", "桶", "N", "Y"),
                sku(2L, 8L, "B002", "件", "Y", "N")));

        Map<Long, String> units = service.resolveSaleUnitByProducts(List.of(8L));
        ShopStandardSkuDisplay display = service.resolveStandardSkuDisplay(List.of(8L)).get(8L);

        assertEquals("件", units.get(8L));
        assertEquals("B002", display.getSkuCode());
        assertEquals("件", display.getSaleUnit());
        assertEquals(8L, display.getStockProductId());
        assertEquals(1, display.getQuantityFactor());
    }

    @Test
    void pieceSettingCountsPieces() {
        stubCanonical();
        when(productMapper.selectById(40L)).thenReturn(product(40L, "山泉18.9L"));
        when(skuMapper.selectById(23L)).thenReturn(inventorySku(23L, 40L, "件", "PIECE", 3, new BigDecimal("2")));

        List<ShopInventoryUnit> units = service.toInventoryUnits(40L, 23L, 2);

        assertEquals(1, units.size());
        assertEquals(32L, units.get(0).getProductId());
        assertEquals(6, units.get(0).getQuantity());
        assertEquals("件", units.get(0).getSaleUnit());
    }

    @Test
    void barrelSettingCountsBarrelsEvenWhenSaleUnitIsPiece() {
        stubCanonical();
        when(productMapper.selectById(40L)).thenReturn(product(40L, "山泉18.9L"));
        when(skuMapper.selectById(23L)).thenReturn(inventorySku(23L, 40L, "件", "BARREL", 4, new BigDecimal("2")));

        List<ShopInventoryUnit> units = service.toInventoryUnits(40L, 23L, 2);

        assertEquals(1, units.size());
        assertEquals(31L, units.get(0).getProductId());
        assertEquals(8, units.get(0).getQuantity());
    }

    @Test
    void unsetTypeDefaultsToBarrelUsingBaseBarrelQty() {
        stubCanonical();
        when(productMapper.selectById(40L)).thenReturn(product(40L, "山泉18.9L"));
        when(skuMapper.selectById(23L)).thenReturn(inventorySku(23L, 40L, "件", null, null, new BigDecimal("2")));

        List<ShopInventoryUnit> units = service.toInventoryUnits(40L, 23L, 3);

        assertEquals(31L, units.get(0).getProductId());
        assertEquals(6, units.get(0).getQuantity());
    }

    @Test
    void unsetTypeRoundsBaseBarrelQtyPerUnitThenMultipliesSaleQty() {
        stubCanonical();
        when(productMapper.selectById(40L)).thenReturn(product(40L, "山泉18.9L"));
        when(skuMapper.selectById(23L)).thenReturn(inventorySku(23L, 40L, "件", null, null, new BigDecimal("0.5")));

        List<ShopInventoryUnit> half = service.toInventoryUnits(40L, 23L, 2);

        assertEquals(31L, half.get(0).getProductId());
        assertEquals(2, half.get(0).getQuantity());

        when(skuMapper.selectById(23L)).thenReturn(inventorySku(23L, 40L, "件", null, null, new BigDecimal("2.5")));

        List<ShopInventoryUnit> twoAndHalf = service.toInventoryUnits(40L, 23L, 2);

        assertEquals(31L, twoAndHalf.get(0).getProductId());
        assertEquals(6, twoAndHalf.get(0).getQuantity());
    }

    @Test
    void bundleUsesItsOwnSettingAndIgnoresComponents() {
        stubCanonical();
        when(productMapper.selectById(11L)).thenReturn(bundleProduct(11L, "家庭套餐"));
        when(skuMapper.selectById(12L)).thenReturn(inventorySku(12L, 11L, "件", "PIECE", 5, new BigDecimal("9")));

        List<ShopInventoryUnit> units = service.toInventoryUnits(11L, 12L, 2);

        assertEquals(1, units.size());
        assertEquals(32L, units.get(0).getProductId());
        assertEquals(10, units.get(0).getQuantity());
        verify(bundleItemMapper, never()).selectList(any());
    }

    @Test
    void standardPieceQtyIsZeroForBarrel() {
        ShopProductSku barrel = inventorySku(23L, 40L, "件", "BARREL", 4, new BigDecimal("2"));
        ShopProductSku piece = inventorySku(24L, 41L, "件", "PIECE", 3, new BigDecimal("2"));
        ShopProductSku unset = inventorySku(25L, 42L, "件", null, null, new BigDecimal("2"));

        assertEquals(0, service.standardPieceQty(barrel, 2));
        assertEquals(6, service.standardPieceQty(piece, 2));
        assertEquals(0, service.standardPieceQty(unset, 3));
    }

    @Test
    void ordinarySpecWithoutCoefficientDefaultsToOneBarrel() {
        stubCanonical();
        when(productMapper.selectById(40L)).thenReturn(product(40L, "山泉18.9L"));
        when(skuMapper.selectById(23L)).thenReturn(inventorySku(23L, 40L, "件", null, null, null));

        List<ShopInventoryUnit> units = service.toInventoryUnits(40L, 23L, 1);

        assertEquals(1, units.size());
        assertEquals(31L, units.get(0).getProductId());
        assertEquals(1, units.get(0).getQuantity());
    }

    @Test
    void onlyCanonicalBarrelAndPieceAreInventoryProducts() {
        stubCanonical();

        assertEquals(true, service.isStandardInventoryProduct(31L));
        assertEquals(true, service.isStandardInventoryProduct(32L));
        assertEquals(false, service.isStandardInventoryProduct(40L));
    }

    private void stubCanonical() {
        when(productMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                product(31L, "标准桶一桶"),
                product(32L, "标准件一件"),
                product(40L, "山泉18.9L")));
        when(skuMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                pricedSku(21L, 31L, "桶", "Y", new BigDecimal("1")),
                pricedSku(22L, 32L, "件", "Y", new BigDecimal("2"))));
    }

    private static ShopProduct bundleProduct(Long id, String name) {
        ShopProduct product = product(id, name);
        product.setProductForm("BUNDLE");
        return product;
    }

    private static ShopProductBundleItem bundleItem(Long bundleProductId, Long componentSkuId) {
        return bundleItem(bundleProductId, componentSkuId, null);
    }

    private static ShopProductBundleItem bundleItem(Long bundleProductId, Long componentSkuId, Integer quantity) {
        ShopProductBundleItem item = new ShopProductBundleItem();
        item.setBundleProductId(bundleProductId);
        item.setBundleSkuId(12L);
        item.setComponentSkuId(componentSkuId);
        item.setComponentQuantity(quantity);
        return item;
    }

    private static ShopProductSku sku(Long id, Long productId, String skuCode, String saleUnit,
                                      String minSku, String isDefault) {
        ShopProductSku sku = pricedSku(id, productId, saleUnit, minSku, null);
        sku.setSkuCode(skuCode);
        sku.setIsDefault(isDefault);
        return sku;
    }

    private static ShopProductSku pricedSku(Long id, Long productId, String saleUnit,
                                            String minSku, BigDecimal baseBarrelQty) {
        ShopProductSku sku = new ShopProductSku();
        sku.setId(id);
        sku.setProductId(productId);
        sku.setSaleUnit(saleUnit);
        sku.setBundleComponentEnabled(minSku);
        sku.setBaseBarrelQty(baseBarrelQty);
        return sku;
    }

    private static ShopProductSku inventorySku(Long id, Long productId, String saleUnit,
                                               String inventoryUnit, Integer inventoryQty,
                                               BigDecimal baseBarrelQty) {
        ShopProductSku sku = pricedSku(id, productId, saleUnit, "N", baseBarrelQty);
        sku.setInventoryUnit(inventoryUnit);
        sku.setInventoryQty(inventoryQty);
        return sku;
    }

    private static ShopProduct product(Long id, String name) {
        ShopProduct product = new ShopProduct();
        product.setId(id);
        product.setProductName(name);
        return product;
    }
}
