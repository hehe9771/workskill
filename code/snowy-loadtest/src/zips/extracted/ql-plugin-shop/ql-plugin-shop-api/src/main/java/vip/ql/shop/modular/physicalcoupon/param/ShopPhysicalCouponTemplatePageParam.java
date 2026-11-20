/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城实物券模板分页查询参数
 */
@Getter
@Setter
public class ShopPhysicalCouponTemplatePageParam {

    @Schema(description = "券种名称")
    private String couponName;

    @Schema(description = "绑定商品ID")
    private Long productId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式")
    private String sortOrder;
}
