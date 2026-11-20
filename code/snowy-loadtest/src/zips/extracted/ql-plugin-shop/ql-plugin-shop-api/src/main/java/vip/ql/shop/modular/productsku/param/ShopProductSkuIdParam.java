/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 商品SKU表Id参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductSkuIdParam {

    /** 主键 */
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;
}
