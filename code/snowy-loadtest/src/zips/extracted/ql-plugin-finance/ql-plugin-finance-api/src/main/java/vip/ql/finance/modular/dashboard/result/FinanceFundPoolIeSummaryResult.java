/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务资金资金池Ie汇总出参
 */
@Getter
@Setter
public class FinanceFundPoolIeSummaryResult {

    @Schema(description = "资金池类型")
    private String poolType;

    @Schema(description = "资金池名称")
    private String poolName;

    @Schema(description = "周期 daily/weekly/monthly")
    private String periodType;

    @Schema(description = "周期展示文案")
    private String periodLabel;

    @Schema(description = "收入合计")
    private BigDecimal incomeTotal;

    @Schema(description = "支出合计")
    private BigDecimal expenseTotal;

    @Schema(description = "结余")
    private BigDecimal balance;

    @Schema(description = "收入构成")
    private List<FinanceIncomeExpenseItemResult> incomeItems;

    @Schema(description = "支出构成")
    private List<FinanceIncomeExpenseItemResult> expenseItems;
}
