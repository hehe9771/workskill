/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 实物券转赠流水
 */
@Getter
@Setter
@TableName("shop_physical_coupon_transfer")
public class ShopPhysicalCouponTransfer extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "转出人")
    private Long fromUserId;

    @Schema(description = "转入人")
    private Long toUserId;

    @Schema(description = "券模板ID")
    private Long templateId;

    @Schema(description = "转赠数量")
    private Integer quantity;

    @Schema(description = "原始发行人快照")
    private Long issuerUserId;

    @Schema(description = "备注")
    private String remark;
}
