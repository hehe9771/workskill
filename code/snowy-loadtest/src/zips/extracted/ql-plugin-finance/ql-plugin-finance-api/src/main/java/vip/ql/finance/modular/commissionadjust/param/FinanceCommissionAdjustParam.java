/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 佣金补扣操作参数
 */
@Getter
@Setter
public class FinanceCommissionAdjustParam {

    @Schema(description = "用户ID")
    @NotNull(message = "用户不能为空")
    private Long userId;

    @Schema(description = "角色ID")
    @NotNull(message = "角色不能为空")
    private Long roleId;

    @Schema(description = "金额")
    @NotNull(message = "金额不能为空")
    private BigDecimal amount;

    @Schema(description = "订单号（选填）")
    private String orderNo;

    @Schema(description = "备注")
    @NotBlank(message = "备注不能为空")
    private String remark;

    @Schema(description = "图形验证码，扣佣金必填")
    private String validCode;

    @Schema(description = "图形验证码请求号，扣佣金必填")
    private String validCodeReqNo;

    @Schema(description = "当前角色余额不足时，一并扣款的其他角色ID，可多选")
    private List<Long> extraRoleIds;
}
