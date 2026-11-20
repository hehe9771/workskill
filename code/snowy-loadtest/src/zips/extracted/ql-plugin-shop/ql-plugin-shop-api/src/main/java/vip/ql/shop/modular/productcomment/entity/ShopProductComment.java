/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品评论表实体
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
@TableName("shop_product_comment")
public class ShopProductComment {

    /** 主键 */
    @TableId
    @Schema(description = "主键")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private String tenantId;

    /** 商品ID */
    @Schema(description = "商品ID")
    private Long productId;

    /** 订单ID */
    @Schema(description = "订单ID")
    private Long orderId;

    /** 用户ID */
    @Schema(description = "用户ID")
    private Long userId;

    /** 用户编号（CID） */
    @TableField(exist = false)
    @Schema(description = "用户编号（CID）")
    private Integer cid;

    /** 规格ID */
    @Schema(description = "规格ID")
    private Long skuId;

    /** 商品评分1-5 */
    @Schema(description = "商品评分1-5")
    private Integer productScore;

    /** 物流评分1-5 */
    @Schema(description = "物流评分1-5")
    private Integer logisticsScore;

    /** 客服评分1-5 */
    @Schema(description = "客服评分1-5")
    private Integer serviceScore;

    /** 评论内容 */
    @Schema(description = "评论内容")
    private String content;

    /** 评论图片 */
    @Schema(description = "评论图片")
    private String images;

    /** 虚拟评价 */
    @Schema(description = "虚拟评价")
    private String isVirtual;

    /** 匿名评价 */
    @Schema(description = "匿名评价：Y/N")
    private String anonymousFlag;

    /** 点赞数 */
    @Schema(description = "点赞数")
    private Integer likeCount;

    /** 客服回复内容 */
    @Schema(description = "客服回复内容")
    private String replyContent;

    /** 客服回复时间 */
    @Schema(description = "客服回复时间")
    private Date replyTime;

    /** 显示状态 */
    @Schema(description = "显示状态")
    private String status;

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
