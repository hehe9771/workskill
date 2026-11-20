/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 库存展示用的标准 SKU：套餐展开到最小 SKU，普通商品用自身最小 SKU。
 */
@Getter
@Setter
public class ShopStandardSkuDisplay {

    @Schema(description = "库存行上的商品ID")
    private Long productId;

    @Schema(description = "库存应记到的商品ID。套餐且只含一种最小SKU时，是该最小SKU商品")
    private Long stockProductId;

    @Schema(description = "一份销售商品折成库存商品的数量。库存行本身已是目标商品时为1")
    private Integer quantityFactor;

    @Schema(description = "标准SKU商品名称，空则沿用库存行原名称")
    private String productName;

    @Schema(description = "标准SKU编码")
    private String skuCode;

    @Schema(description = "标准SKU销售单位")
    private String saleUnit;

    /** 套餐记到最小 SKU 商品；没有换算目标时仍用原商品。 */
    public static long targetOf(ShopStandardSkuDisplay display, long sourceProductId) {
        if (display == null || display.getStockProductId() == null) {
            return sourceProductId;
        }
        return display.getStockProductId();
    }

    /** 原商品就是库存商品时不放大数量。 */
    public static int factorOf(ShopStandardSkuDisplay display, long sourceProductId) {
        if (display == null || display.getStockProductId() == null
                || display.getStockProductId().equals(sourceProductId)) {
            return 1;
        }
        Integer factor = display.getQuantityFactor();
        return factor == null || factor <= 0 ? 1 : factor;
    }
}
