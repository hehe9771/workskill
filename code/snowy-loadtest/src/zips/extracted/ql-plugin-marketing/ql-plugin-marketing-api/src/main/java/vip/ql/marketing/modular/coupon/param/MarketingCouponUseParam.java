/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 使用优惠券参数
 **/
@Getter
@Setter
public class MarketingCouponUseParam {

    @NotNull(message = "用户优惠券ID不能为空")
    private Long couponUserId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "订单金额不能为空")
    private BigDecimal orderAmount;
}
