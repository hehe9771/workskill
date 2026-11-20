/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 固定页装修保存参数
 */
@Getter
@Setter
public class ShopDiyFixedSaveParam {

    @NotBlank(message = "templateCode不能为空")
    @Schema(description = "固定页模板编码：member/category/product_detail")
    private String templateCode;

    @NotBlank(message = "页面配置不能为空")
    @Schema(description = "固定页专属JSON")
    private String value;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "页面标题")
    private String title;
}
