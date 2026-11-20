/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 优惠券分页参数
 **/
@Getter
@Setter
public class MarketingCouponPageParam {

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "优惠券类型")
    private String couponType;

    @Schema(description = "优惠券种类")
    private String couponCategory;

    @Schema(description = "领取方式")
    private String receiveType;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "搜索关键字")
    private String searchKey;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式")
    private String sortOrder;
}
