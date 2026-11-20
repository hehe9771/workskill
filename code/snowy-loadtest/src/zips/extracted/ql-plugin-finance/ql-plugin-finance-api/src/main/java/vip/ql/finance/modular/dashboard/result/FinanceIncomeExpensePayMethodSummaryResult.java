/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 平台收入支付方式构成汇总
 */
@Getter
@Setter
public class FinanceIncomeExpensePayMethodSummaryResult {

    @Schema(description = "统计日期")
    private String date;

    @Schema(description = "支付方式明细（仅现金类）")
    private List<FinanceIncomeExpensePayMethodItemResult> items;

    @Schema(description = "现金类合计笔数")
    private Long totalCount;

    @Schema(description = "现金类合计金额")
    private BigDecimal totalAmount;

    @Schema(description = "现金收入")
    private BigDecimal cashAmount;
}
