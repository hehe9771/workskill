/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城实物券核销分页查询参数
 */
@Getter
@Setter
public class ShopPhysicalCouponRedeemPageParam {

    @Schema(description = "持券人")
    private Long holderUserId;

    @Schema(description = "核销人")
    private Long redeemerUserId;

    @Schema(description = "券模板ID")
    private Long templateId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式")
    private String sortOrder;
}
