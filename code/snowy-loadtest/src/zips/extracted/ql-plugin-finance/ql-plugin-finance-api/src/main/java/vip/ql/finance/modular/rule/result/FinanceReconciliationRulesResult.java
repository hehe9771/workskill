/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 自动对账配置。
 */
@Getter
@Setter
public class FinanceReconciliationRulesResult {
    @Schema(description = "自动对账时间，HH:mm")
    private String runTime;
    @Schema(description = "差异预警阈值")
    private BigDecimal warningThreshold;
    @Schema(description = "通知策略 ALWAYS/ABNORMAL/NONE")
    private String notificationMode;
}
