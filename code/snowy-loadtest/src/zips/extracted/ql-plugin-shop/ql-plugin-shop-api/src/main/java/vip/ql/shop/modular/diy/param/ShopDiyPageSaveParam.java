/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 装修页面保存参数（管理端/API调试）
 */
@Getter
@Setter
public class ShopDiyPageSaveParam {

    @Schema(description = "主键，编辑时必填")
    private Long id;

    @Schema(description = "类型：1首页/专题")
    private Integer type;

    @Schema(description = "模板编码")
    private String templateCode;

    @NotBlank(message = "模板名称不能为空")
    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "页面标题")
    private String title;

    @NotBlank(message = "页面配置不能为空")
    @Schema(description = "页面JSON(pageMeta+widgets)")
    private String value;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "Y=启用首页")
    private String status;

    @Schema(description = "是否显示")
    private String isShow;

    @Schema(description = "启用背景色")
    private String isBgColor;

    @Schema(description = "背景色")
    private String colorPicker;

    @Schema(description = "启用背景图")
    private String isBgPic;

    @Schema(description = "背景图")
    private String bgPic;

    @Schema(description = "背景图样式")
    private Integer bgTabVal;
}
