package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.currency.support.CommissionConvertSupport;

import java.math.BigDecimal;

/**
 * C端佣金转出结果。
 */
@Getter
@Setter
public class FinanceCommissionConvertResult {

    @Schema(description = "转出目标 BALANCE/SUBSIDY")
    private String target;

    @Schema(description = "扣减佣金")
    private BigDecimal amount;

    @Schema(description = "手续费")
    private BigDecimal fee;

    @Schema(description = "到账金额")
    private BigDecimal arriveAmount;

    public static FinanceCommissionConvertResult from(CommissionConvertSupport.Quote quote) {
        FinanceCommissionConvertResult result = new FinanceCommissionConvertResult();
        result.setTarget(quote.target());
        result.setAmount(quote.amount());
        result.setFee(quote.fee());
        result.setArriveAmount(quote.arriveAmount());
        return result;
    }
}
