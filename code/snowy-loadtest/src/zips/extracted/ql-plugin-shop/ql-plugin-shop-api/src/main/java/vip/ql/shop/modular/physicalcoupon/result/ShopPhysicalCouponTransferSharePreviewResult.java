/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 商城实物券转赠分享Preview出参
 */
@Getter
@Setter
public class ShopPhysicalCouponTransferSharePreviewResult {

    @Schema(description = "分享码")
    private String shareCode;

    @Schema(description = "券名称")
    private String couponName;

    @Schema(description = "转赠数量")
    private Integer quantity;

    @Schema(description = "转出人展示（脱敏，匿名预览不暴露完整用户ID）")
    private String fromDisplay;

    @Schema(description = "转出人用户ID（匿名预览不返回）")
    private Long fromUserId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "过期时间")
    private Date expireTime;
}
