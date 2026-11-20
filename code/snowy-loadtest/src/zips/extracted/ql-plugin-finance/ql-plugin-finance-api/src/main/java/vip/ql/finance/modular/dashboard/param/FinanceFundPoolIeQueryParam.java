/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务资金资金池Ie查询参数
 */
@Getter
@Setter
public class FinanceFundPoolIeQueryParam {

    @Schema(description = "资金池类型，如 redpacket")
    private String poolType;

    @Schema(description = "周期 daily/weekly/monthly")
    private String periodType;

    @Schema(description = "锚点日期 yyyy-MM-dd")
    private String startDate;

    @Schema(description = "结束日期 yyyy-MM-dd（自定义区间）")
    private String endDate;

    @Schema(description = "收支方向 收入/支出（明细）")
    private String flowType;

    @Schema(description = "业务分类（明细）")
    private String category;

    @Schema(description = "收款户名，佣金提现筛选")
    private String accountName;

    @Schema(description = "当前页（明细）")
    private Long current;

    @Schema(description = "页大小（明细）")
    private Long size;
}
