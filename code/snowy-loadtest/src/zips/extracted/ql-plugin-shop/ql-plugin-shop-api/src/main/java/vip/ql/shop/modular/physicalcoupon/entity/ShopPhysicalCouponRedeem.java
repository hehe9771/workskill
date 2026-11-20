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

import java.math.BigDecimal;

/**
 * 实物券核销单
 */
@Getter
@Setter
@TableName("shop_physical_coupon_redeem")
public class ShopPhysicalCouponRedeem extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "领取/持券人")
    private Long holderUserId;

    @TableField(exist = false)
    @Schema(description = "持券人用户编号（CID）")
    private Integer holderCid;

    @Schema(description = "核销人")
    private Long redeemerUserId;

    @TableField(exist = false)
    @Schema(description = "核销人用户编号（CID）")
    private Integer redeemerCid;

    @Schema(description = "核销方角色ID")
    private Long redeemerRoleId;

    @Schema(description = "券模板ID")
    private Long templateId;

    @Schema(description = "核销数量")
    private Integer quantity;

    @Schema(description = "原始发行人")
    private Long issuerUserId;

    @TableField(exist = false)
    @Schema(description = "发行人用户编号（CID）")
    private Integer issuerCid;

    @Schema(description = "线下交付标记 Y/N")
    private String offlineDelivered;

    @Schema(description = "是否划转待抽红包 Y/N")
    private String redPacketTransferred;

    @Schema(description = "划转待抽红包额度")
    private BigDecimal redPacketAmount;

    @Schema(description = "领取人是否发行人下线 Y/N")
    private String downlineOfIssuer;

    @Schema(description = "状态 DONE/CANCELLED")
    private String status;

    @Schema(description = "备注")
    private String remark;
}
