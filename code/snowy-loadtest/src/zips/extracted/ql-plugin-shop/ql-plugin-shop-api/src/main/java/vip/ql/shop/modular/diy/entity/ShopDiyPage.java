/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 商城装修页面实体
 */
@Getter
@Setter
@TableName("shop_diy_page")
public class ShopDiyPage extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "类型：1首页/专题 3固定页")
    private Integer type;

    @Schema(description = "固定页编码")
    private String templateCode;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "页面标题")
    private String title;

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "页面JSON")
    private String value;

    @Schema(description = "默认快照")
    private String defaultValue;

    @Schema(description = "主题色JSON")
    private String colorData;

    @Schema(description = "Y=当前启用首页")
    private String status;

    @Schema(description = "是否DIY")
    private String isDiy;

    @Schema(description = "是否显示")
    private String isShow;

    @Schema(description = "启用背景色")
    private String isBgColor;

    @Schema(description = "启用背景图")
    private String isBgPic;

    @Schema(description = "背景色")
    private String colorPicker;

    @Schema(description = "背景图")
    private String bgPic;

    @Schema(description = "背景图样式")
    private Integer bgTabVal;
}
