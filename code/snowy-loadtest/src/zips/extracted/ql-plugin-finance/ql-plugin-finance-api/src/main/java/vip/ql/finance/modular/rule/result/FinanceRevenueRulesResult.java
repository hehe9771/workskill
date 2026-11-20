/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 佣金入账规则。
 */
@Getter
@Setter
public class FinanceRevenueRulesResult {
    @Schema(description = "商城订单入账等待天数")
    private Integer shopOrderDays;
    @Schema(description = "配送订单入账等待天数")
    private Integer deliveryOrderDays;
    @Schema(description = "业务订单入账等待天数")
    private Integer businessOrderDays;
    @Schema(description = "推广佣金入账等待天数")
    private Integer promotionCommissionDays;
    @Schema(description = "配送费入账等待天数")
    private Integer deliveryFeeDays;
}
