/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 后台赠送优惠券参数
 **/
@Getter
@Setter
public class MarketingCouponGrantParam {

    @NotNull(message = "优惠券ID不能为空")
    private Long couponId;

    @NotEmpty(message = "用户列表不能为空")
    private List<String> userIdList;
}
