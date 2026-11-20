/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端我的优惠券分页参数
 */
@Getter
@Setter
public class MarketingCouponClientMyPageParam {

    @Schema(description = "使用状态 UNUSED/USED/EXPIRED")
    private String useStatus;
}
