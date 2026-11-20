/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homeconfig.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端首页轮播或导航条目
 */
@Getter
@Setter
public class ShopHomeConfigItemResult {

    @Schema(description = "图片")
    private String imageUrl;

    @Schema(description = "文字")
    private String title;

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
