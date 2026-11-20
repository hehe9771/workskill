/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.product.util.ShopProductFormHelper;
import vip.ql.shop.modular.productbundle.entity.ShopProductBundleItem;
import vip.ql.shop.modular.productbundle.mapper.ShopProductBundleItemMapper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;
import vip.ql.shop.modular.productsku.result.ShopInventoryUnit;
import vip.ql.shop.modular.productsku.result.ShopStandardSkuDisplay;
import vip.ql.shop.modular.productsku.service.ShopSkuBarrelConvertService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商城SKU桶换算服务实现
 *
 * @author lyq
 */
@Service
public class ShopSkuBarrelConvertServiceImpl implements ShopSkuBarrelConvertService {

    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final String DEFAULT_SALE_UNIT = "件";
    private static final String UNIT_BARREL = "桶";
    private static final String UNIT_PIECE = "件";
    private static final String NAME_BARREL = "标准桶";
    private static final String NAME_PIECE = "标准件";

    @Resource
    private ShopProductSkuMapper shopProductSkuMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private ShopProductBundleItemMapper bundleItemMapper;

    /** 销售件数 × SKU 桶基数；数量小于 0 当 0。 */
    @Override
    public BigDecimal toBarrels(Long skuId, int saleQty) {
        int qty = Math.max(saleQty, 0);
        if (qty == 0) {
            return BigDecimal.ZERO;
        }
        return resolveBaseBarrelQty(skuId).multiply(BigDecimal.valueOf(qty));
    }

    /** 按商品解析桶基数后再乘件数，SKU 缺失时也能算。 */
    @Override
    public BigDecimal toBarrelsByProduct(Long productId, int saleQty) {
        int qty = Math.max(saleQty, 0);
        if (qty == 0) {
            return BigDecimal.ZERO;
        }
        return resolveBaseBarrelQtyByProduct(productId).multiply(BigDecimal.valueOf(qty));
    }

    /** SKU 桶基数优先；没填或 ≤0 回落到商品 barrelsPerItem，再不行当 1。 */
    @Override
    public BigDecimal resolveBaseBarrelQty(Long skuId) {
        if (skuId == null) {
            return ONE;
        }
        ShopProductSku sku = shopProductSkuMapper.selectById(skuId);
        if (sku == null) {
            return ONE;
        }
        BigDecimal fromSku = sku.getBaseBarrelQty();
        if (fromSku != null && fromSku.compareTo(BigDecimal.ZERO) > 0) {
            return fromSku;
        }
        return resolveFromProduct(sku.getProductId());
    }

    /** 先找默认 SKU，没有再按 sort 取第一条，最后才用商品级桶数。 */
    @Override
    public BigDecimal resolveBaseBarrelQtyByProduct(Long productId) {
        if (productId == null) {
            return ONE;
        }
        ShopProductSku defaultSku = shopProductSkuMapper.selectOne(new LambdaQueryWrapper<ShopProductSku>()
                .eq(ShopProductSku::getProductId, productId)
                .eq(ShopProductSku::getIsDefault, "Y")
                .last("LIMIT 1"));
        if (defaultSku == null) {
            defaultSku = shopProductSkuMapper.selectOne(new LambdaQueryWrapper<ShopProductSku>()
                    .eq(ShopProductSku::getProductId, productId)
                    .orderByAsc(ShopProductSku::getSortCode)
                    .last("LIMIT 1"));
        }
        if (defaultSku != null) {
            BigDecimal fromSku = defaultSku.getBaseBarrelQty();
            if (fromSku != null && fromSku.compareTo(BigDecimal.ZERO) > 0) {
                return fromSku;
            }
        }
        return resolveFromProduct(productId);
    }

    /** 销售单位缺省「件」。 */
    @Override
    public String resolveSaleUnitByProduct(Long productId) {
        if (productId == null) {
            return DEFAULT_SALE_UNIT;
        }
        return resolveSaleUnitByProducts(List.of(productId)).getOrDefault(productId, DEFAULT_SALE_UNIT);
    }

    /** 批量取销售单位：同一商品优先最小 SKU，再取默认规格。 */
    @Override
    public Map<Long, String> resolveSaleUnitByProducts(Collection<Long> productIds) {
        Map<Long, String> result = new HashMap<>();
        List<Long> ids = distinctIds(productIds);
        if (ids.isEmpty()) {
            return result;
        }
        Map<Long, ShopProductSku> bestByProduct = bestSkuByProduct(ids);
        for (Long id : ids) {
            ShopProductSku sku = bestByProduct.get(id);
            result.put(id, sku == null
                    ? DEFAULT_SALE_UNIT
                    : StrUtil.blankToDefault(sku.getSaleUnit(), DEFAULT_SALE_UNIT));
        }
        return result;
    }

    /**
     * 套餐展示成组成中的最小 SKU；没有套餐组成时，用商品自己的最小 SKU。
     */
    @Override
    public Map<Long, ShopStandardSkuDisplay> resolveStandardSkuDisplay(Collection<Long> productIds) {
        Map<Long, ShopStandardSkuDisplay> result = new HashMap<>();
        List<Long> ids = distinctIds(productIds);
        if (ids.isEmpty()) {
            return result;
        }
        List<ShopProductBundleItem> bundleItems = ObjectUtil.defaultIfNull(bundleItemMapper.selectList(
                new LambdaQueryWrapper<ShopProductBundleItem>()
                        .in(ShopProductBundleItem::getBundleProductId, ids)), List.of());
        Map<Long, List<ShopProductBundleItem>> linesByBundle = new HashMap<>();
        List<Long> componentSkuIds = new ArrayList<>();
        for (ShopProductBundleItem item : bundleItems) {
            if (item == null || item.getBundleProductId() == null || item.getComponentSkuId() == null) {
                continue;
            }
            linesByBundle.computeIfAbsent(item.getBundleProductId(), key -> new ArrayList<>()).add(item);
            componentSkuIds.add(item.getComponentSkuId());
        }
        Map<Long, ShopProductSku> componentSkuById = loadSkuByIds(componentSkuIds);
        List<Long> componentProductIds = new ArrayList<>();
        for (ShopProductSku sku : componentSkuById.values()) {
            if (sku != null && sku.getProductId() != null && isMinSku(sku)) {
                componentProductIds.add(sku.getProductId());
            }
        }
        Map<Long, ShopProduct> componentProducts = loadProducts(componentProductIds);
        Map<Long, ShopProductSku> ownBest = bestSkuByProduct(ids);
        for (Long id : ids) {
            ShopStandardSkuDisplay display = new ShopStandardSkuDisplay();
            display.setProductId(id);
            display.setStockProductId(id);
            display.setQuantityFactor(1);
            ShopProductSku standard = singleMinComponent(linesByBundle.get(id), componentSkuById);
            if (standard != null) {
                ShopProduct product = componentProducts.get(standard.getProductId());
                if (product != null) {
                    display.setProductName(StrUtil.trim(product.getProductName()));
                }
                display.setSkuCode(StrUtil.trim(standard.getSkuCode()));
                display.setSaleUnit(StrUtil.blankToDefault(standard.getSaleUnit(), DEFAULT_SALE_UNIT));
                if (standard.getProductId() != null) {
                    display.setStockProductId(standard.getProductId());
                    if (!standard.getProductId().equals(id)) {
                        display.setQuantityFactor(componentFactor(linesByBundle.get(id), componentSkuById,
                                standard.getProductId()));
                    }
                }
            } else {
                ShopProductSku own = ownBest.get(id);
                display.setSkuCode(own == null ? null : StrUtil.trim(own.getSkuCode()));
                display.setSaleUnit(own == null
                        ? DEFAULT_SALE_UNIT
                        : StrUtil.blankToDefault(own.getSaleUnit(), DEFAULT_SALE_UNIT));
            }
            result.put(id, display);
        }
        return result;
    }

    /**
     * 按规格上的库存类型和数量入账；套餐按套餐规格入账，不展开组成。
     */
    @Override
    public List<ShopInventoryUnit> toInventoryUnits(Long productId, Long skuId, int saleQty) {
        if (saleQty <= 0 || productId == null) {
            return List.of();
        }
        ShopProduct product = shopProductMapper.selectById(productId);
        if (product == null || ShopProductFormHelper.isVirtual(product)) {
            return List.of();
        }
        Canonical canon = loadCanonical();
        Map<Long, ShopInventoryUnit> merged = new java.util.LinkedHashMap<>();
        ShopProductSku sku = resolveSaleSku(productId, skuId);
        addInventoryUnit(merged, canon, product, sku, saleQty);
        return new ArrayList<>(merged.values());
    }

    @Override
    public String inventoryUnitOf(ShopProductSku sku) {
        if (sku != null && INVENTORY_PIECE.equalsIgnoreCase(StrUtil.trim(sku.getInventoryUnit()))) {
            return INVENTORY_PIECE;
        }
        return INVENTORY_BARREL;
    }

    @Override
    public int inventoryQtyOf(ShopProductSku sku) {
        if (sku != null && sku.getInventoryQty() != null && sku.getInventoryQty() > 0) {
            return sku.getInventoryQty();
        }
        BigDecimal base = sku == null ? null : sku.getBaseBarrelQty();
        int rounded = base == null ? 0 : base.setScale(0, RoundingMode.HALF_UP).intValue();
        return Math.max(rounded, 1);
    }

    @Override
    public int standardPieceQty(ShopProductSku sku, int saleQty) {
        if (sku == null || saleQty <= 0 || !INVENTORY_PIECE.equals(inventoryUnitOf(sku))) {
            return 0;
        }
        return Math.multiplyExact(saleQty, inventoryQtyOf(sku));
    }

    /** 采购、补货只能记到唯一的标准桶或标准件，不能另开商品行。 */
    @Override
    public boolean isStandardInventoryProduct(Long productId) {
        if (productId == null) {
            return false;
        }
        Canonical canon = loadCanonical();
        return productId.equals(canon.barrelId()) || productId.equals(canon.pieceId());
    }

    /** 库存账标准桶商品ID，全库未配置时为 null。 */
    @Override
    public Long resolveStandardBarrelProductId() {
        return loadCanonical().barrelId();
    }

    /** 库存账标准件商品ID，全库未配置时为 null。 */
    @Override
    public Long resolveStandardPieceProductId() {
        return loadCanonical().pieceId();
    }

    private void addInventoryUnit(Map<Long, ShopInventoryUnit> merged, Canonical canon,
                                  ShopProduct product, ShopProductSku sku, int qty) {
        if (product == null || qty <= 0 || ShopProductFormHelper.isVirtual(product)) {
            return;
        }
        int per = inventoryQtyOf(sku);
        int total = Math.multiplyExact(qty, per);
        if (INVENTORY_PIECE.equals(inventoryUnitOf(sku))) {
            mergeUnit(merged, requireCanonical(canon.piece(), "未配置标准件"), "件", total);
            return;
        }
        mergeUnit(merged, requireCanonical(canon.barrel(), "未配置标准桶"), "桶", total);
    }

    private static ShopProduct requireCanonical(ShopProduct product, String message) {
        if (product == null || product.getId() == null) {
            throw new CommonException(message);
        }
        return product;
    }

    private static void mergeUnit(Map<Long, ShopInventoryUnit> merged, ShopProduct target, String unit, int qty) {
        ShopInventoryUnit current = merged.get(target.getId());
        if (current == null) {
            ShopInventoryUnit created = new ShopInventoryUnit();
            created.setProductId(target.getId());
            created.setProductName(StrUtil.trim(target.getProductName()));
            created.setSaleUnit(unit);
            created.setQuantity(qty);
            merged.put(target.getId(), created);
            return;
        }
        current.setQuantity(current.getQuantity() + qty);
    }

    private ShopProductSku resolveSaleSku(Long productId, Long skuId) {
        if (skuId != null) {
            return shopProductSkuMapper.selectById(skuId);
        }
        return bestSkuByProduct(List.of(productId)).get(productId);
    }

    /** 全库只认名称里带标准桶、标准件的商品，同名取销售单位匹配且 id 最小的一条。 */
    private Canonical loadCanonical() {
        List<ShopProduct> named = ObjectUtil.defaultIfNull(shopProductMapper.selectList(
                new LambdaQueryWrapper<ShopProduct>()
                        .and(w -> w.like(ShopProduct::getProductName, NAME_BARREL)
                                .or().like(ShopProduct::getProductName, NAME_PIECE))
                        .orderByAsc(ShopProduct::getId)), List.of());
        List<Long> ids = new ArrayList<>();
        for (ShopProduct product : named) {
            if (product != null && product.getId() != null && StrUtil.isNotBlank(product.getProductName())) {
                ids.add(product.getId());
            }
        }
        Map<Long, ShopProductSku> skus = bestSkuByProduct(ids);
        return new Canonical(pickCanonical(named, skus, NAME_BARREL, UNIT_BARREL),
                pickCanonical(named, skus, NAME_PIECE, UNIT_PIECE));
    }

    private static ShopProduct pickCanonical(List<ShopProduct> products, Map<Long, ShopProductSku> skus,
                                             String nameToken, String saleUnit) {
        ShopProduct chosen = null;
        boolean chosenUnit = false;
        for (ShopProduct product : products) {
            if (product == null || product.getId() == null || StrUtil.isBlank(product.getProductName())
                    || !product.getProductName().contains(nameToken)) {
                continue;
            }
            ShopProductSku sku = skus.get(product.getId());
            boolean unitOk = sku != null && saleUnit.equals(StrUtil.blankToDefault(sku.getSaleUnit(), ""));
            if (chosen == null || (unitOk && !chosenUnit) || (unitOk == chosenUnit && product.getId() < chosen.getId())) {
                chosen = product;
                chosenUnit = unitOk;
            }
        }
        return chosen;
    }

    private record Canonical(ShopProduct barrel, ShopProduct piece) {
        private Long barrelId() {
            return barrel == null ? null : barrel.getId();
        }

        private Long pieceId() {
            return piece == null ? null : piece.getId();
        }
    }

    /** 组成里只有一种最小 SKU 商品时，库存按这一种展示。 */
    private static ShopProductSku singleMinComponent(List<ShopProductBundleItem> lines,
                                                     Map<Long, ShopProductSku> componentSkuById) {
        if (CollUtil.isEmpty(lines) || componentSkuById == null || componentSkuById.isEmpty()) {
            return null;
        }
        ShopProductSku chosen = null;
        Long productId = null;
        for (ShopProductBundleItem line : lines) {
            ShopProductSku sku = componentSkuById.get(line.getComponentSkuId());
            if (sku == null || !isMinSku(sku) || sku.getProductId() == null) {
                continue;
            }
            if (productId == null) {
                productId = sku.getProductId();
                chosen = sku;
                continue;
            }
            if (!productId.equals(sku.getProductId())) {
                return null;
            }
            if (isPreferredDefaultSku(sku, chosen)) {
                chosen = sku;
            }
        }
        return chosen;
    }

    /** 一份套餐里，同一种最小 SKU 的组成数量相加。没填按 1。 */
    private static int componentFactor(List<ShopProductBundleItem> lines,
                                       Map<Long, ShopProductSku> componentSkuById,
                                       Long componentProductId) {
        if (CollUtil.isEmpty(lines) || componentProductId == null) {
            return 1;
        }
        int sum = 0;
        for (ShopProductBundleItem line : lines) {
            ShopProductSku sku = componentSkuById.get(line.getComponentSkuId());
            if (sku == null || !isMinSku(sku) || !componentProductId.equals(sku.getProductId())) {
                continue;
            }
            int qty = line.getComponentQuantity() == null || line.getComponentQuantity() <= 0
                    ? 1 : line.getComponentQuantity();
            sum += qty;
        }
        return sum > 0 ? sum : 1;
    }

    private Map<Long, ShopProductSku> bestSkuByProduct(List<Long> productIds) {
        Map<Long, ShopProductSku> bestByProduct = new HashMap<>();
        if (CollUtil.isEmpty(productIds)) {
            return bestByProduct;
        }
        List<ShopProductSku> skus = ObjectUtil.defaultIfNull(shopProductSkuMapper.selectList(new LambdaQueryWrapper<ShopProductSku>()
                .in(ShopProductSku::getProductId, productIds)
                .and(w -> w.isNull(ShopProductSku::getDeleteFlag).or().ne(ShopProductSku::getDeleteFlag, "DELETED"))
                .orderByAsc(ShopProductSku::getSortCode)
                .orderByDesc(ShopProductSku::getId)), List.of());
        for (ShopProductSku sku : skus) {
            if (sku == null || sku.getProductId() == null) {
                continue;
            }
            ShopProductSku existing = bestByProduct.get(sku.getProductId());
            if (existing == null || isPreferredDefaultSku(sku, existing)) {
                bestByProduct.put(sku.getProductId(), sku);
            }
        }
        return bestByProduct;
    }

    private Map<Long, ShopProductSku> loadSkuByIds(List<Long> skuIds) {
        Map<Long, ShopProductSku> result = new HashMap<>();
        List<Long> ids = distinctIds(skuIds);
        if (ids.isEmpty()) {
            return result;
        }
        List<ShopProductSku> skus = ObjectUtil.defaultIfNull(shopProductSkuMapper.selectList(new LambdaQueryWrapper<ShopProductSku>()
                .in(ShopProductSku::getId, ids)), List.of());
        for (ShopProductSku sku : skus) {
            if (sku != null && sku.getId() != null) {
                result.put(sku.getId(), sku);
            }
        }
        return result;
    }

    private Map<Long, ShopProduct> loadProducts(List<Long> productIds) {
        Map<Long, ShopProduct> result = new HashMap<>();
        List<Long> ids = distinctIds(productIds);
        if (ids.isEmpty()) {
            return result;
        }
        List<ShopProduct> products = ObjectUtil.defaultIfNull(shopProductMapper.selectList(new LambdaQueryWrapper<ShopProduct>()
                .in(ShopProduct::getId, ids)), List.of());
        for (ShopProduct product : products) {
            if (product != null && product.getId() != null) {
                result.put(product.getId(), product);
            }
        }
        return result;
    }

    private static List<Long> distinctIds(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    private static boolean isDefaultSkuFlag(String isDefault) {
        return "Y".equalsIgnoreCase(isDefault) || "YES".equalsIgnoreCase(isDefault);
    }

    private static boolean isMinSku(ShopProductSku sku) {
        return sku != null && "Y".equalsIgnoreCase(sku.getBundleComponentEnabled());
    }

    /** 优先最小 SKU，其次默认规格；同级时优先有销售单位、且 id 更新的 SKU */
    private static boolean isPreferredDefaultSku(ShopProductSku candidate, ShopProductSku existing) {
        boolean candMin = isMinSku(candidate);
        boolean existMin = isMinSku(existing);
        if (candMin != existMin) {
            return candMin;
        }
        boolean candDefault = isDefaultSkuFlag(candidate.getIsDefault());
        boolean existDefault = isDefaultSkuFlag(existing.getIsDefault());
        if (candDefault && !existDefault) {
            return true;
        }
        if (candDefault == existDefault) {
            boolean candHasUnit = StrUtil.isNotBlank(candidate.getSaleUnit());
            boolean existHasUnit = StrUtil.isNotBlank(existing.getSaleUnit());
            if (candHasUnit && !existHasUnit) {
                return true;
            }
            if (candHasUnit == existHasUnit) {
                return Long.compare(candidate.getId(), existing.getId()) > 0;
            }
        }
        return false;
    }

    /** 商品 barrelsPerItem ≤0 或没填都当 1 桶，避免业绩按 0 算。 */
    private BigDecimal resolveFromProduct(Long productId) {
        if (productId == null) {
            return ONE;
        }
        ShopProduct product = shopProductMapper.selectById(productId);
        Integer barrels = product == null ? null : product.getBarrelsPerItem();
        int n = ObjectUtil.defaultIfNull(barrels, 1);
        return n > 0 ? BigDecimal.valueOf(n) : ONE;
    }

    /** 展示用：保留最多 4 位小数 */
    public static BigDecimal displayBarrels(BigDecimal barrels) {
        if (barrels == null) {
            return BigDecimal.ZERO;
        }
        return barrels.setScale(4, RoundingMode.HALF_UP).stripTrailingZeros();
    }
}
