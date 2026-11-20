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
 * 商城实物券核销入参
 */
@Getter
@Setter
public class ShopPhysicalCouponRedeemParam {

    @Schema(description = "持券人用户ID")
    @NotNull(message = "持券人不能为空")
    private Long holderUserId;

    @Schema(description = "券模板ID")
    @NotNull(message = "券模板不能为空")
    private Long templateId;

    @Schema(description = "核销数量")
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;

    @Schema(description = "核销方角色ID（盟主/服务商角色账户）")
    @NotNull(message = "核销角色不能为空")
    private Long redeemerRoleId;

    @Schema(description = "原始发行人（可选，指定持仓批次）")
    private Long issuerUserId;

    @Schema(description = "备注")
    private String remark;
}
