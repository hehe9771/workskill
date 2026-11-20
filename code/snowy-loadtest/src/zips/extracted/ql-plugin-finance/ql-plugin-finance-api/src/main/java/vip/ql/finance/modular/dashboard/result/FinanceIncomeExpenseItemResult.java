/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务收入支出明细出参
 */
@Getter
@Setter
public class FinanceIncomeExpenseItemResult {

    @Schema(description = "类型")
    private String type;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "占比")
    private BigDecimal ratio;
}
