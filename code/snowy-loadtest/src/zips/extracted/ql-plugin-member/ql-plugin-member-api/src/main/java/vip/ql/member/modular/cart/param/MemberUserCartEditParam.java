/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * 购物车编辑参数
 */
@Getter
@Setter
public class MemberUserCartEditParam {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "quantity不能为空")
    @Positive(message = "quantity必须大于0")
    private Integer quantity;
}
