/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务Report明细出参
 */
@Getter
@Setter
public class FinanceReportItemResult {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "报表名称")
    private String name;

    @Schema(description = "最近生成时间")
    private String lastRun;

    @Schema(description = "记录数")
    private Long recordCount;
}
