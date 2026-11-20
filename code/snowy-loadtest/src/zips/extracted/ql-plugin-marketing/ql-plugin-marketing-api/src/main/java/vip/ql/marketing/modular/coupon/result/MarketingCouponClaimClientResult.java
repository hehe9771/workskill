/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端可领取优惠券结果。
 */
@Getter
@Setter
public class MarketingCouponClaimClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "优惠券名称")
    private String couponName;
    @Schema(description = "优惠券类型")
    private String couponType;
    @Schema(description = "面值")
    private BigDecimal faceValue;
    @Schema(description = "最低消费金额")
    private BigDecimal minAmount;
    @Schema(description = "使用时间类型")
    private String validType;
    @Schema(description = "领取后有效天数")
    private Integer validDays;
    @Schema(description = "使用开始时间")
    private Date validStartTime;
    @Schema(description = "使用结束时间")
    private Date validEndTime;
    @Schema(description = "适用范围名称")
    private String applyScopeNames;
    @Schema(description = "是否可领取")
    private Boolean canReceive;
    @Schema(description = "用户已领取数量")
    private Integer userReceivedCount;

    public static MarketingCouponClaimClientResult from(MarketingCoupon source) {
        MarketingCouponClaimClientResult result = new MarketingCouponClaimClientResult();
        result.setId(source.getId());
        result.setCouponName(source.getCouponName());
        result.setCouponType(source.getCouponType());
        result.setFaceValue(source.getFaceValue());
        result.setMinAmount(source.getMinAmount());
        result.setValidType(source.getValidType());
        result.setValidDays(source.getValidDays());
        result.setValidStartTime(source.getValidStartTime());
        result.setValidEndTime(source.getValidEndTime());
        result.setApplyScopeNames(source.getApplyScopeNames());
        result.setCanReceive(source.getCanReceive());
        result.setUserReceivedCount(source.getUserReceivedCount());
        return result;
    }
}
