/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 提现统计
 */
@Getter
@Setter
public class FinanceUserCashSummaryResult {

    @Schema(description = "待审核笔数")
    private Long pendingCount;

    @Schema(description = "待审核总额")
    private BigDecimal pendingAmount;

    @Schema(description = "今日提现金额")
    private BigDecimal todayAmount;

    @Schema(description = "今日提现笔数")
    private Long todayCount;

    @Schema(description = "打款中金额")
    private BigDecimal processingAmount;

    @Schema(description = "打款中笔数")
    private Long processingCount;

    @Schema(description = "打款失败金额")
    private BigDecimal failedAmount;

    @Schema(description = "打款失败笔数")
    private Long failedCount;

    @Schema(description = "本月累计金额")
    private BigDecimal monthAmount;

    @Schema(description = "本月累计笔数")
    private Long monthCount;
}
