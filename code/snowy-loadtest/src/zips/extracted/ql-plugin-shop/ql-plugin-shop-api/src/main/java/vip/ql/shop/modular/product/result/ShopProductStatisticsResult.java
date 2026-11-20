/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商品维护统计结果
 *
 * @author ql
 */
@Getter
@Setter
public class ShopProductStatisticsResult {

    @Schema(description = "商品总数")
    private Long totalCount;

    @Schema(description = "上架商品数")
    private Long onShelfCount;

    @Schema(description = "仓库中商品数")
    private Long warehouseCount;

    @Schema(description = "首单商品数")
    private Long firstOrderCount;

    @Schema(description = "复购商品数")
    private Long repurchaseCount;

    @Schema(description = "品牌数量")
    private Long brandCount;

    @Schema(description = "低库存商品数")
    private Long lowStockCount;
}
