/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城实物券模板编辑参数
 */
@Getter
@Setter
public class ShopPhysicalCouponTemplateEditParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "券种名称")
    @NotBlank(message = "券种名称不能为空")
    private String couponName;

    @Schema(description = "面额单位")
    private String unit;

    @Schema(description = "绑定套餐商品ID")
    private Long productId;

    @Schema(description = "支付成功发放数量N")
    @NotNull(message = "发放数量不能为空")
    private Integer issueQty;

    @Schema(description = "状态 ENABLE/DISABLE")
    private String status;

    @Schema(description = "备注")
    private String remark;
}
