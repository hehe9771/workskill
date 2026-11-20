/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 退款金去向配置
 */
@Getter
@Setter
public class FinanceRefundFundRulesResult {

    public static final String BALANCE = "BALANCE";
    public static final String REFUND_CREDIT = "REFUND_CREDIT";

    @Schema(description = "售后非余额部分去向 BALANCE/REFUND_CREDIT")
    private String afterSaleNonBalanceDest;
    @Schema(description = "订金退款去向 BALANCE/REFUND_CREDIT")
    private String depositDest;

    @Schema(description = "只有现金部分可进退款金，其余原路退回。未开启时整单原路退")
    private Boolean cashOnlyRefundGold;
}
