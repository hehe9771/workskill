/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务CurrencyAccount调账入参
 */
@Getter
@Setter
public class FinanceCurrencyAccountAdjustParam {
    @NotNull(message = "userId不能为空")
    private Long userId;
    @NotBlank(message = "currencyCode不能为空")
    private String currencyCode;
    @NotNull(message = "amount不能为空")
    private BigDecimal amount;
    private String remark;
}
