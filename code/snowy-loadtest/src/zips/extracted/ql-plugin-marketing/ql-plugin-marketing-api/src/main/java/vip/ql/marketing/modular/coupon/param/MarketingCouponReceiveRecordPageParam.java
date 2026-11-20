/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 领取记录分页参数
 **/
@Getter
@Setter
public class MarketingCouponReceiveRecordPageParam {

    private Integer current;

    private Integer size;

    @NotNull(message = "优惠券ID不能为空")
    private Long couponId;

    private String useStatus;

    private String searchKey;

    @Schema(description = "用户编号（CID）或内部用户ID")
    private Long userId;
}
