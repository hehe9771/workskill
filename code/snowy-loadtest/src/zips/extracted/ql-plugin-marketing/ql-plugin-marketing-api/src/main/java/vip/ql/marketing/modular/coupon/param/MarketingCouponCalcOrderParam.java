/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 下单优惠券抵扣计算参数
 **/
@Getter
@Setter
public class MarketingCouponCalcOrderParam {

    @NotNull(message = "用户优惠券ID不能为空")
    private Long couponUserId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "订单金额不能为空")
    private BigDecimal orderAmount;

    @Schema(description = "商品ID列表")
    private List<Long> productIdList;

    @Schema(description = "商品分类ID列表")
    private List<Long> categoryIdList;

    @Schema(description = "品牌ID列表")
    private List<Long> brandIdList;
}
