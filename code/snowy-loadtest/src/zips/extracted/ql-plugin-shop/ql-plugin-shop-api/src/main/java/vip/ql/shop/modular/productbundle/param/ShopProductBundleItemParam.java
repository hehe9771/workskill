/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productbundle.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城商品套餐明细入参
 */
@Getter
@Setter
public class ShopProductBundleItemParam {
    private Long bundleSkuId;
    @NotNull(message = "组成SKU不能为空")
    private Long componentSkuId;
    @Min(value = 1, message = "套餐组成数量必须大于0")
    private Integer componentQuantity;
    @Schema(description = "排序")
    private Integer sortCode;
}
