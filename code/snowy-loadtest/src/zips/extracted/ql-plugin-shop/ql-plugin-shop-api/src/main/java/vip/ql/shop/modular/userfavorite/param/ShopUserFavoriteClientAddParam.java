/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城用户收藏C端新增参数
 */
@Getter
@Setter
@Schema(description = "C端添加收藏参数")
public class ShopUserFavoriteClientAddParam {

    @NotNull(message = "productId不能为空")
    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;
}
