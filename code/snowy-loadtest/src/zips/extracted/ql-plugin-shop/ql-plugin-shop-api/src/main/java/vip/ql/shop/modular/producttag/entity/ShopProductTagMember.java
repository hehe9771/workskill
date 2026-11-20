/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 标签指定会员可见
 **/
@Getter
@Setter
@TableName("shop_product_tag_member")
public class ShopProductTagMember extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "标签ID")
    private Long tagId;

    @Schema(description = "会员用户ID")
    private Long userId;

    @Schema(description = "本人可见 Y/N")
    private String seeSelf;

    @Schema(description = "直推可见 Y/N")
    private String seeDirect;

    @Schema(description = "团队可见 Y/N")
    private String seeTeam;
}
