package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 数据中心补贴金。文案仍叫佣金，数字只算签到佣金。
 */
@Getter
@Setter
public class FinanceSubsidyGoldSummaryResult {

    @Schema(description = "可转出")
    private BigDecimal available = BigDecimal.ZERO;

    @Schema(description = "冻结")
    private BigDecimal frozen = BigDecimal.ZERO;

    @Schema(description = "已转出")
    private BigDecimal converted = BigDecimal.ZERO;
}
