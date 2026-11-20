/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 优惠券添加参数
 **/
@Getter
@Setter
public class MarketingCouponAddParam {

    @NotBlank(message = "优惠券名称不能为空")
    private String couponName;

    @NotBlank(message = "优惠券类型不能为空")
    private String couponType;

    private String couponCategory;

    @NotBlank(message = "领取方式不能为空")
    private String receiveType;

    @NotBlank(message = "适用类型不能为空")
    private String applyType;

    private BigDecimal faceValue;

    private String thresholdType;

    private BigDecimal minAmount;

    private String validType;

    private Integer validDays;

    private Date validStartTime;

    private Date validEndTime;

    private String receiveTimeType;

    private Date receiveStartTime;

    private Date receiveEndTime;

    private String isLimited;

    private Integer totalCount;

    private Integer limitPerUser;

    private String status;

    @Schema(description = "适用范围ID列表")
    private List<Long> applyScopeIdList;

    private Integer sortCode;
}
