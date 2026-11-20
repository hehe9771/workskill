/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端创建充值单参数
 */
@Getter
@Setter
public class FinanceRechargeClientCreateParam {

    @Schema(description = "充值金额")
    @NotNull(message = "充值金额不能为空")
    @DecimalMin(value = "0.01", message = "充值金额必须大于0")
    private BigDecimal amount;
}
