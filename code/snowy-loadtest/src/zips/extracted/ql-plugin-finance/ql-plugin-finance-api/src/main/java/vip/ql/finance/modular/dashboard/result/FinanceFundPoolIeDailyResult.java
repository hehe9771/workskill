/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务资金资金池IeDaily出参
 */
@Getter
@Setter
public class FinanceFundPoolIeDailyResult {

    @Schema(description = "统计日 yyyy-MM-dd")
    private String statDate;

    @Schema(description = "收入合计")
    private BigDecimal incomeTotal;

    @Schema(description = "支出合计")
    private BigDecimal expenseTotal;

    @Schema(description = "结余")
    private BigDecimal balance;
}
