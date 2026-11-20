/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务Dividend资金池汇总出参
 */
@Getter
@Setter
public class FinanceDividendPoolSummaryResult {

    @Schema(description = "股东池累计入账")
    private BigDecimal shareholderIncomeTotal;

    @Schema(description = "股东池已发放")
    private BigDecimal shareholderDistributedTotal;

    @Schema(description = "股东池余额")
    private BigDecimal shareholderBalance;

    @Schema(description = "联创池累计入账")
    private BigDecimal cofounderIncomeTotal;

    @Schema(description = "联创池已发放")
    private BigDecimal cofounderDistributedTotal;

    @Schema(description = "联创池余额")
    private BigDecimal cofounderBalance;

    @Schema(description = "基金池余额(累计)")
    private BigDecimal fundBalance;

    @Schema(description = "基金池累计划入")
    private BigDecimal fundTransferInTotal;

    @Schema(description = "本月股东入池笔数")
    private Long monthShareholderIncomeCount;

    @Schema(description = "本月股东入池金额")
    private BigDecimal monthShareholderIncomeAmount;

    @Schema(description = "本月股东可划拨至基金池")
    private BigDecimal monthShareholderTransferable;

    @Schema(description = "本月联创入池笔数")
    private Long monthCofounderIncomeCount;

    @Schema(description = "本月联创入池金额")
    private BigDecimal monthCofounderIncomeAmount;

    @Schema(description = "本月联创可划拨至基金池")
    private BigDecimal monthCofounderTransferable;

    @Schema(description = "待发放笔数")
    private Long pendingDistributionCount;

    @Schema(description = "待发放金额")
    private BigDecimal pendingDistributionAmount;
}
