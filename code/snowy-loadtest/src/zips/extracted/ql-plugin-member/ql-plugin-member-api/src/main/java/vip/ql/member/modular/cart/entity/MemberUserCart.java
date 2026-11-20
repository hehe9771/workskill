/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 购物车实体
 */
@Getter
@Setter
@TableName("member_user_cart")
public class MemberUserCart extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "SKU ID")
    private Long skuId;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "起购数量，空按1")
    @TableField(exist = false)
    private Integer minBuyQty;

    @Schema(description = "商品名称")
    @TableField(exist = false)
    private String productName;

    @Schema(description = "规格描述")
    @TableField(exist = false)
    private String specDesc;

    @Schema(description = "主图")
    @TableField(exist = false)
    private String mainImage;

    @Schema(description = "单价")
    @TableField(exist = false)
    private BigDecimal price;

    @Schema(description = "SKU库存")
    @TableField(exist = false)
    private Integer skuStock;

    @Schema(description = "商品形态 SINGLE/BUNDLE/VIRTUAL")
    @TableField(exist = false)
    private String productForm;

    @Schema(description = "商品配送方式字典值，逗号分隔")
    @TableField(exist = false)
    private String deliveryMode;

    @Schema(description = "供应商ID")
    @TableField(exist = false)
    private Long supplierId;

    @Schema(description = "失效原因")
    @TableField(exist = false)
    private String invalidReason;

    @Schema(description = "失效说明")
    @TableField(exist = false)
    private String invalidMessage;
}
