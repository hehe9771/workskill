/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务收入支出汇总出参
 */
@Getter
@Setter
public class FinanceIncomeExpenseSummaryResult {

    @Schema(description = "收入合计")
    private BigDecimal incomeTotal;

    @Schema(description = "现金收入：固定现金渠道，加上货币配置中标记为现金的抵扣")
    private BigDecimal cashIncome;

    @Schema(description = "支出合计")
    private BigDecimal expenseTotal;

    @Schema(description = "结余")
    private BigDecimal balance;

    @Schema(description = "收入构成")
    private List<FinanceIncomeExpenseItemResult> incomeItems;

    @Schema(description = "支出构成")
    private List<FinanceIncomeExpenseItemResult> expenseItems;

    @Schema(description = "收款方式汇总（全口径，合计=收入合计）")
    private List<FinanceIncomeExpensePayMethodItemResult> incomePayItems;

    @Schema(description = "付款方式汇总（退款按原路渠道，其余按平台内部/线下结算/营销成本归类）")
    private List<FinanceIncomeExpensePayMethodItemResult> expensePayItems;

    @Schema(description = "余额流水最近有数据日期 yyyy-MM-dd，供前端默认跳转")
    private String latestDataDate;
}
