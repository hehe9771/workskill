/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户收藏实体
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
@TableName("shop_user_favorite")
public class ShopUserFavorite {

    /** 主键 */
    @TableId
    @Schema(description = "主键")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private String tenantId;

    /** 用户ID */
    @Schema(description = "用户ID")
    private Long userId;

    /** 用户编号（CID） */
    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    /** 商品ID */
    @Schema(description = "商品ID")
    private Long productId;

    /** 删除标志 */
    @Schema(description = "删除标志")
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private String deleteFlag;

    /** 创建时间 */
    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 创建用户 */
    @Schema(description = "创建用户")
    @TableField(fill = FieldFill.INSERT)
    private String createUser;

    /** 更新时间 */
    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.UPDATE)
    private Date updateTime;

    /** 更新用户 */
    @Schema(description = "更新用户")
    @TableField(fill = FieldFill.UPDATE)
    private String updateUser;
}
