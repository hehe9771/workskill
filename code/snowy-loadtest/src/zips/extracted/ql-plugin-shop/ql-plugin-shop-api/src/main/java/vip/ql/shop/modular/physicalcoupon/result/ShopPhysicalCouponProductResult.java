/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C 端实物套餐可购商品（绑定 PHYSICAL_COUPON + PAY_SUCCESS）
 */
@Getter
@Setter
public class ShopPhysicalCouponProductResult {

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "默认可售 SKU")
    private Long skuId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "售价")
    private BigDecimal price;

    @Schema(description = "权益项ID")
    private String benefitItemId;

    @Schema(description = "是否可购 YES/NO")
    private String enabled;
}
