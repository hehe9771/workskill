/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 入账统计
 */
@Getter
@Setter
public class FinanceRevenueSummaryResult {

    @Schema(description = "累计佣金金额")
    private BigDecimal totalCommissionAmount;

    @Schema(description = "累计佣金笔数")
    private Long totalCommissionCount;

    @Schema(description = "已入账金额")
    private BigDecimal settledAmount;

    @Schema(description = "本月已入账笔数")
    private Long monthSettledCount;

    @Schema(description = "入账失败金额")
    private BigDecimal failedAmount;

    @Schema(description = "入账失败笔数")
    private Long failedCount;

    @Schema(description = "今日自动入账金额")
    private BigDecimal todaySettledAmount;

    @Schema(description = "今日自动入账笔数")
    private Long todaySettledCount;

    @Schema(description = "待处理金额")
    private BigDecimal pendingAmount;

    @Schema(description = "待处理笔数")
    private Long pendingCount;

    @Schema(description = "本月入账笔数")
    private Long monthCount;
}
