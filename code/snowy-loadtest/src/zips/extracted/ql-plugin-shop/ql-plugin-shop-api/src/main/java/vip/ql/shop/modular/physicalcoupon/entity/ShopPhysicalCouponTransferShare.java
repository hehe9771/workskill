/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 实物券转赠分享码
 */
@Getter
@Setter
@TableName("shop_physical_coupon_transfer_share")
public class ShopPhysicalCouponTransferShare extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "分享码")
    private String shareCode;

    @Schema(description = "转出人")
    private Long fromUserId;

    @Schema(description = "券模板ID")
    private Long templateId;

    @Schema(description = "转赠数量")
    private Integer quantity;

    @Schema(description = "原始发行人快照")
    private Long issuerUserId;

    @Schema(description = "状态 ENABLE|USED|CANCELLED|EXPIRED")
    private String status;

    @Schema(description = "过期时间")
    private Date expireTime;

    @Schema(description = "领取人")
    private Long acceptedUserId;

    @Schema(description = "关联转赠流水ID")
    private Long transferLogId;
}
