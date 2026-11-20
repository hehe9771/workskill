/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务Dividend资金池转赠入参
 */
@Getter
@Setter
public class FinanceDividendPoolTransferParam {

    @NotBlank
    @Schema(description = "源池类型 shareholder/cofounder")
    private String fromPoolType;

    @NotNull
    @DecimalMin(value = "0.01", message = "划拨金额必须大于0")
    @Schema(description = "划拨金额")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;
}
