/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * 购物车添加参数
 */
@Getter
@Setter
@Schema(description = "购物车添加参数")
public class MemberUserCartAddParam {

    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "productId不能为空")
    private Long productId;

    @Schema(description = "SKU ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "skuId不能为空")
    private Long skuId;

    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "quantity不能为空")
    @Positive(message = "quantity必须大于0")
    private Integer quantity;
}
