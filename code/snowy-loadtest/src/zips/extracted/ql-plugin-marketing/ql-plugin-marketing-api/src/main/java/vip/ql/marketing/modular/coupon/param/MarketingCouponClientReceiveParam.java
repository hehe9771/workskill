/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * C端领取优惠券参数
 */
@Getter
@Setter
public class MarketingCouponClientReceiveParam {

    @Schema(description = "优惠券ID")
    @NotNull(message = "couponId不能为空")
    private Long couponId;
}
