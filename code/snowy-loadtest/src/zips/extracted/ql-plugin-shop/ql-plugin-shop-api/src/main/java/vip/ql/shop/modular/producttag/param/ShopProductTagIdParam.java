/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 商品功能标签Id参数
 **/
@Getter
@Setter
public class ShopProductTagIdParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
}
