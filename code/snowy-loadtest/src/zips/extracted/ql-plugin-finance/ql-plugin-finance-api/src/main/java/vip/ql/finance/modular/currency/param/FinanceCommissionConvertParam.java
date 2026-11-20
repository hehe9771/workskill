package vip.ql.finance.modular.currency.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端佣金转出参数。
 */
@Getter
@Setter
public class FinanceCommissionConvertParam {

    @Schema(description = "转出目标 BALANCE/SUBSIDY")
    @NotBlank(message = "转出目标不能为空")
    private String target;

    @Schema(description = "转出金额")
    @NotNull(message = "转出金额不能为空")
    @DecimalMin(value = "0.01", message = "转出金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "客户端幂等键")
    @NotBlank(message = "clientRequestId不能为空")
    @Size(max = 64, message = "clientRequestId长度不能超过64")
    private String clientRequestId;

    @Schema(description = "收款用户编码，空则转入自己")
    @Size(max = 32, message = "用户编码长度不能超过32")
    private String toUserCode;

    @Schema(description = "当前身份。USER=普通会员，其余为角色编码")
    @Size(max = 64, message = "角色编码长度不能超过64")
    private String roleCode;
}
