/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城实物券转赠分享Accept入参
 */
@Getter
@Setter
public class ShopPhysicalCouponTransferShareAcceptParam {

    @Schema(description = "转赠分享码")
    @NotBlank(message = "分享码不能为空")
    private String shareCode;
}
