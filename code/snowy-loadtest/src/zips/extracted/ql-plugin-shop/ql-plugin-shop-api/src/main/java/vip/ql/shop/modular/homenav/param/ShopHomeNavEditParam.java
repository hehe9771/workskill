/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homenav.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 首页导航编辑
 */
@Getter
@Setter
public class ShopHomeNavEditParam extends ShopHomeNavAddParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;
}
