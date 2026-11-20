/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.benefitadjust.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 权益调整操作参数（金额按方向由 Service 校验，无类级强制）
 */
@Getter
@Setter
public class FinanceBenefitAdjustParam {

    @Schema(description = "用户ID")
    @NotNull(message = "用户不能为空")
    private Long userId;

    @Schema(description = "角色ID")
    @NotNull(message = "角色不能为空")
    private Long roleId;

    @Schema(description = "权益类型")
    private String benefitType;

    @Schema(description = "名额种类 PROMOTER/STATION")
    private String quotaKind;

    @Schema(description = "权益项ID")
    private Long itemId;

    @Schema(description = "数量")
    private Integer qty;

    @Schema(description = "金额（选填）")
    private BigDecimal amount;

    @Schema(description = "支付方式 WECHAT/ALIPAY/CASH/BANK/OFFLINE")
    private String payMethod;

    @Schema(description = "备注")
    private String remark;
}
