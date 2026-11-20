/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务收入支出查询参数
 */
@Getter
@Setter
public class FinanceIncomeExpenseQueryParam {

    @Schema(description = "周期 daily/weekly/monthly/range")
    private String periodType;

    @Schema(description = "开始日期 yyyy-MM-dd")
    private String startDate;

    @Schema(description = "结束日期 yyyy-MM-dd")
    private String endDate;
}
