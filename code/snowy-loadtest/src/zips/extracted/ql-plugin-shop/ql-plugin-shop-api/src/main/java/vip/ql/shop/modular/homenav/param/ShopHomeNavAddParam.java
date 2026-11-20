/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homenav.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 首页导航新增
 */
@Getter
@Setter
public class ShopHomeNavAddParam {

    @Schema(description = "图片")
    @NotBlank(message = "图片不能为空")
    @Size(max = 500)
    private String imageUrl;

    @Schema(description = "文字")
    @NotBlank(message = "文字不能为空")
    @Size(max = 8, message = "文字不能超过8字")
    private String title;

    @Schema(description = "权重，越大越靠前")
    private Integer weight;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @Schema(description = "跳转类型 PAGE/MINIPROGRAM/H5")
    private String linkType;

    @Schema(description = "本小程序路径")
    private String pagePath;

    @Schema(description = "其他小程序AppID")
    private String miniAppId;

    @Schema(description = "其他小程序路径")
    private String miniPath;

    @Schema(description = "H5地址")
    private String h5Url;
}
