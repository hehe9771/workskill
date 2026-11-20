/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务收入支出详情入参
 */
@Getter
@Setter
public class FinanceIncomeExpenseDetailParam extends FinanceIncomeExpenseQueryParam {

    @Schema(description = "收支方向 income/expense")
    private String direction;

    @Schema(description = "明细类型，可选过滤")
    private String type;

    @Schema(description = "页码")
    private Long current;

    @Schema(description = "每页条数")
    private Long size;

    @Schema(description = "用户编号（CID）或内部用户ID")
    private Long userId;

    @Schema(description = "收款户名，佣金提现筛选")
    private String accountName;
}
