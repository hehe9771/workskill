/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 购物车Id参数
 */
@Getter
@Setter
public class MemberUserCartIdParam {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;
}
