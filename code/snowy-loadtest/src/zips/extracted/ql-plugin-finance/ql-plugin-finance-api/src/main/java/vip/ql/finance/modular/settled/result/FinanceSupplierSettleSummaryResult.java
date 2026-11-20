/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 供应商结算概览统计结果
 */
@Getter
@Setter
public class FinanceSupplierSettleSummaryResult {

    @Schema(description = "待结算订单数")
    private Long pendingCount;

    @Schema(description = "待结算供应商应结总额")
    private BigDecimal pendingAmount;

    @Schema(description = "今日已结算供应商应结总额")
    private BigDecimal todaySettledAmount;

    @Schema(description = "累计已结算供应商应结总额")
    private BigDecimal totalSettledAmount;

    @Schema(description = "待审核提现单数")
    private Long pendingAuditCount;

    @Schema(description = "待审核提现金额")
    private BigDecimal pendingAuditAmount;

    @Schema(description = "待打款提现单数")
    private Long pendingPayCount;

    @Schema(description = "待打款提现金额")
    private BigDecimal pendingPayAmount;
}
