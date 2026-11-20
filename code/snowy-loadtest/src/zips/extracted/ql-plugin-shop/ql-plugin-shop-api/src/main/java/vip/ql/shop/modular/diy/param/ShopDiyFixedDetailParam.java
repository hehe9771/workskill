/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 固定页装修详情参数
 */
@Getter
@Setter
public class ShopDiyFixedDetailParam {

    @NotBlank(message = "templateCode不能为空")
    @Schema(description = "固定页模板编码：member/category/product_detail")
    private String templateCode;
}
