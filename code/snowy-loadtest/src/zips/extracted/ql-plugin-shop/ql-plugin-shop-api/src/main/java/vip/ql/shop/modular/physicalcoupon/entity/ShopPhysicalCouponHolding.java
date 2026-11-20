/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 用户实物券持仓
 */
@Getter
@Setter
@TableName("shop_physical_coupon_holding")
public class ShopPhysicalCouponHolding extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "持有人")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "持有人用户编号（CID）")
    private Integer cid;

    @Schema(description = "券模板ID")
    private Long templateId;

    @Schema(description = "持仓数量")
    private Integer quantity;

    @Schema(description = "原始发行人(代付人优先/买家)")
    private Long issuerUserId;

    @TableField(exist = false)
    @Schema(description = "发行人用户编号（CID）")
    private Integer issuerCid;

    @Schema(description = "来源订单")
    private Long sourceOrderId;

    @TableField(exist = false)
    @Schema(description = "券种名称")
    private String couponName;

    @TableField(exist = false)
    @Schema(description = "单位")
    private String unit;
}
