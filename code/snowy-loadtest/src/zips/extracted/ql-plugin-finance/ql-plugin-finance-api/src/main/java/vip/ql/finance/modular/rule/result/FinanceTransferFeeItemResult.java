/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 单场景转账手续费规则。
 */
@Getter
@Setter
public class FinanceTransferFeeItemResult {
    @Schema(description = "计费模式：RATE 比例 / FIXED 固定金额")
    private String mode;
    @Schema(description = "比例手续费（0–100，RATE 模式生效）")
    private BigDecimal ratePercent;
    @Schema(description = "固定手续费（FIXED 模式生效）")
    private BigDecimal fixedAmount;
    @Schema(description = "最低转出金额（0 表示不限制）")
    private BigDecimal minAmount;
    @Schema(description = "最多转出金额（0 表示不限制）")
    private BigDecimal maxAmount;
}
