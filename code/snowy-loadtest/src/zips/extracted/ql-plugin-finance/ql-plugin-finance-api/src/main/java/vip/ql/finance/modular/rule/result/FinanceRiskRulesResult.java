/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 风控规则
 */
@Getter
@Setter
public class FinanceRiskRulesResult {

    @Schema(description = "风控规则列表")
    private List<RuleItem> rules;

    @Schema(description = "是否启用大额预警")
    private Boolean enabled;

    @Schema(description = "阈值模式 WITHDRAW_AUTO_AUDIT / FIXED")
    private String thresholdMode;

    @Schema(description = "FIXED 模式固定阈值")
    private BigDecimal fixedThreshold;

    @Schema(description = "高风险倍数（相对阈值）")
    private BigDecimal highMultiple;

    @Schema(description = "申请时触发")
    private Boolean triggerOnApply;

    @Schema(description = "审核通过时触发")
    private Boolean triggerOnAuditPass;

    @Getter
    @Setter
    public static class RuleItem {
        @Schema(description = "规则编码")
        private String ruleCode;
        @Schema(description = "规则名称")
        private String ruleName;
        @Schema(description = "条件类型")
        private String conditionType;
        @Schema(description = "条件值1")
        private BigDecimal primaryValue;
        @Schema(description = "条件值2")
        private BigDecimal secondaryValue;
        @Schema(description = "条件值3")
        private BigDecimal tertiaryValue;
        @Schema(description = "预警等级 high / medium / low")
        private String riskLevel;
        @Schema(description = "自动处置 ALERT / LIMIT_WITHDRAW / FREEZE_ACCOUNT")
        private String autoAction;
        @Schema(description = "状态")
        private Boolean enabled;
    }
}
