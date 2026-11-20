/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 优惠券改状态参数
 **/
@Getter
@Setter
public class MarketingCouponChangeStatusParam {

    @NotNull(message = "id不能为空")
    private Long id;

    @NotBlank(message = "状态不能为空")
    private String status;
}
