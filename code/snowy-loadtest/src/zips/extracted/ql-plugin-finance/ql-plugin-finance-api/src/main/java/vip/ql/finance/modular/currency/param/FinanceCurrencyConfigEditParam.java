/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务Currency配置编辑参数
 */
@Getter
@Setter
public class FinanceCurrencyConfigEditParam {
    @NotNull(message = "id不能为空")
    private Long id;
    @NotBlank(message = "currencyCode不能为空")
    private String currencyCode;
    @NotBlank(message = "currencyName不能为空")
    private String currencyName;
    private String currencySymbol;
    @NotNull(message = "conversionRate不能为空")
    @DecimalMin(value = "0.0001", message = "conversionRate必须大于等于0.0001")
    private BigDecimal conversionRate;
    private Integer docPrecision;
    private String allowOverdraft;
    private String category;
    private String isCash;
    private Integer sortCode;
    private String status;
}
