/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 下单优惠券抵扣计算结果
 **/
@Getter
@Setter
public class MarketingCouponCalcResult {

    @Schema(description = "是否可用")
    private Boolean available;

    @Schema(description = "不可用原因")
    private String message;

    @Schema(description = "用户优惠券ID")
    private Long couponUserId;

    @Schema(description = "优惠券ID")
    private Long couponId;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "抵扣金额")
    private BigDecimal discountAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;
}
