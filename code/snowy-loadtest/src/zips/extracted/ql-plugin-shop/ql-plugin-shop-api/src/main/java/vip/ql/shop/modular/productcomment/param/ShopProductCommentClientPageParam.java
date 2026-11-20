/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城商品评价C端分页查询参数
 */
@Getter
@Setter
@Schema(description = "C端商品评价分页参数")
public class ShopProductCommentClientPageParam {

    @NotNull(message = "productId不能为空")
    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;
}
