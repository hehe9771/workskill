/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.audit.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 审计统计
 */
@Getter
@Setter
public class FinanceAuditSummaryResult {

    @Schema(description = "今日操作数")
    private Long todayCount;

    @Schema(description = "昨日操作数")
    private Long yesterdayCount;

    @Schema(description = "审核操作数")
    private Long auditCount;

    @Schema(description = "今日审核通过数")
    private Long auditPassCount;

    @Schema(description = "今日审核拒绝数")
    private Long auditRejectCount;

    @Schema(description = "成功数")
    private Long successCount;

    @Schema(description = "失败数")
    private Long failCount;

    @Schema(description = "资金变动金额")
    private BigDecimal financeChangeAmount;

    @Schema(description = "资金变动笔数")
    private Long financeChangeCount;
}
