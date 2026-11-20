/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homebanner.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 商城首页轮播
 */
@Getter
@Setter
@TableName("shop_home_banner")
public class ShopHomeBanner extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "图片")
    private String imageUrl;

    @Schema(description = "文字")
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
