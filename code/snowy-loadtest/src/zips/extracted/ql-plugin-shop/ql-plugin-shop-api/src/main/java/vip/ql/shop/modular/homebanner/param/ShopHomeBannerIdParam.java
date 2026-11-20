/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homebanner.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 首页轮播主键
 */
@Getter
@Setter
public class ShopHomeBannerIdParam {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;
}
