/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城商品图片入参
 */
@Getter
@Setter
public class ShopProductImageParam {

    @Schema(description = "图片URL")
    @NotBlank(message = "imageUrl不能为空")
    private String imageUrl;

    @Schema(description = "图片类型 MAIN/DETAIL")
    private String imageType;

    @Schema(description = "排序")
    private Integer sortCode;
}
