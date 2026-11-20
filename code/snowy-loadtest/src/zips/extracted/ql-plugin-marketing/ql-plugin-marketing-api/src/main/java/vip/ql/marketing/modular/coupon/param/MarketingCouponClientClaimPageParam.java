/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * C端可领取优惠券分页参数。
 */
@Getter
@Setter
public class MarketingCouponClientClaimPageParam {

    @NotNull(message = "当前页不能为空")
    @Min(value = 1, message = "当前页必须大于0")
    @Schema(description = "当前页")
    private Integer current = 1;

    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数必须大于0")
    @Max(value = 100, message = "每页条数不能超过100")
    @Schema(description = "每页条数")
    private Integer size = 20;
}
