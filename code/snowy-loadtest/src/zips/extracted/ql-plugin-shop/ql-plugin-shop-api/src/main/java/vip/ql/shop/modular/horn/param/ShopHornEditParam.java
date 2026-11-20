/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 云喇叭编辑
 */
@Getter
@Setter
public class ShopHornEditParam extends ShopHornAddParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;
}
