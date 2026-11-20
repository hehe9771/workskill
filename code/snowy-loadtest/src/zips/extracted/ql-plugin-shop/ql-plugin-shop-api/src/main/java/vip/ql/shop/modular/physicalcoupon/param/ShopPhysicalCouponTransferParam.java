/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城实物券转赠入参
 */
@Getter
@Setter
public class ShopPhysicalCouponTransferParam {

    @Schema(description = "转入用户ID")
    @NotNull(message = "转入用户不能为空")
    private Long toUserId;

    @Schema(description = "券模板ID")
    @NotNull(message = "券模板不能为空")
    private Long templateId;

    @Schema(description = "数量")
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;

    @Schema(description = "原始发行人（可选，指定持仓批次）")
    private Long issuerUserId;

    @Schema(description = "备注")
    private String remark;
}
