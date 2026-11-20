/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端用户优惠券结果。
 */
@Getter
@Setter
public class MarketingCouponUserClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "优惠券ID")
    private Long couponId;
    @Schema(description = "使用状态")
    private String useStatus;
    @Schema(description = "有效开始时间")
    private Date validStartTime;
    @Schema(description = "有效结束时间")
    private Date validEndTime;
    @Schema(description = "优惠券名称")
    private String couponName;
    @Schema(description = "优惠券类型")
    private String couponType;
    @Schema(description = "面值")
    private BigDecimal faceValue;
    @Schema(description = "抵扣金额")
    private BigDecimal discountAmount;

    public static MarketingCouponUserClientResult from(MarketingCouponUser source) {
        MarketingCouponUserClientResult result = new MarketingCouponUserClientResult();
        result.setId(source.getId());
        result.setCouponId(source.getCouponId());
        result.setUseStatus(source.getUseStatus());
        result.setValidStartTime(source.getValidStartTime());
        result.setValidEndTime(source.getValidEndTime());
        result.setCouponName(source.getCouponName());
        result.setCouponType(source.getCouponType());
        result.setFaceValue(source.getFaceValue());
        result.setDiscountAmount(source.getDiscountAmount());
        return result;
    }
}
