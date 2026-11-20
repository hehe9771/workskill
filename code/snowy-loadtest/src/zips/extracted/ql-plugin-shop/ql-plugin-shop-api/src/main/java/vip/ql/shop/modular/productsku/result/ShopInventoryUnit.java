/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 配送站、仓储中心实际入账的库存单位。只有标准桶和标准件。
 */
@Getter
@Setter
public class ShopInventoryUnit {

    @Schema(description = "标准桶或标准件商品ID")
    private Long productId;

    @Schema(description = "标准桶或标准件商品名称")
    private String productName;

    @Schema(description = "销售单位：桶或件")
    private String saleUnit;

    @Schema(description = "入账数量。标准件按件，桶按桶，普通规格已折成标准桶")
    private int quantity;
}
