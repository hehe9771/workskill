/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.service;

import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.result.ShopInventoryUnit;
import vip.ql.shop.modular.productsku.result.ShopStandardSkuDisplay;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * SKU ↔ 标准桶换算（全系统唯一入口）
 * @author lyq
 */
public interface ShopSkuBarrelConvertService {

    String INVENTORY_PIECE = "PIECE";
    String INVENTORY_BARREL = "BARREL";

    /**
     * 销售数量折合标准桶数
     */
    BigDecimal toBarrels(Long skuId, int saleQty);

    /**
     * 按商品默认 SKU 折合标准桶
     */
    BigDecimal toBarrelsByProduct(Long productId, int saleQty);

    /**
     * 解析 SKU 的标准桶系数（1 销售单位 = N 桶）
     */
    BigDecimal resolveBaseBarrelQty(Long skuId);

    /**
     * 按商品解析默认 SKU 系数
     */
    BigDecimal resolveBaseBarrelQtyByProduct(Long productId);

    /**
     * 按商品解析默认 SKU 销售单位（件/桶/瓶等），缺失时返回「件」
     */
    String resolveSaleUnitByProduct(Long productId);

    /**
     * 批量解析商品默认销售单位。同一商品优先「最小SKU」，再取默认规格。
     */
    Map<Long, String> resolveSaleUnitByProducts(Collection<Long> productIds);

    /**
     * 库存展示口径：套餐换成组成里的最小 SKU，其余商品用自身最小 SKU 的单位和编码。
     */
    Map<Long, ShopStandardSkuDisplay> resolveStandardSkuDisplay(Collection<Long> productIds);

    /**
     * 把一笔销售折成配送站、仓储只认的标准桶和标准件。
     * 套餐按套餐规格入账，不展开组成。
     */
    List<ShopInventoryUnit> toInventoryUnits(Long productId, Long skuId, int saleQty);

    String inventoryUnitOf(ShopProductSku sku);

    int inventoryQtyOf(ShopProductSku sku);

    int standardPieceQty(ShopProductSku sku, int saleQty);

    /**
     * 是否就是库存账上的那一个标准桶或标准件。采购和补货只允许这两种。
     */
    boolean isStandardInventoryProduct(Long productId);

    /**
     * 库存账标准桶商品ID，全库未配置时返回 null。
     */
    Long resolveStandardBarrelProductId();

    /**
     * 库存账标准件商品ID，全库未配置时返回 null。
     */
    Long resolveStandardPieceProductId();
}
