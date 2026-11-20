/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 提现规则保存参数
 */
@Getter
@Setter
public class FinanceWithdrawRuleSaveParam {

    /** 角色未配置手续费，或身份匹配不到提现规则时的兜底费率（%） */
    public static final BigDecimal DEFAULT_SERVICE_RATE = new BigDecimal("6");

    @NotEmpty(message = "规则列表不能为空")
    @Schema(description = "规则列表")
    private List<RuleItem> rules;

    @Getter
    @Setter
    public static class RuleItem {
        @Schema(description = "角色类型编码")
        private String roleCode;
        @Schema(description = "角色名称")
        private String roleName;
        @Schema(description = "该身份是否允许提现，关闭后 C 端不显示提现按钮")
        private Boolean withdrawAllowed;
        @Schema(description = "最低提现金额")
        private BigDecimal minAmount;
        @Schema(description = "提现频次（天）")
        private Integer frequencyDays;
        @Schema(description = "自动审核限额")
        private BigDecimal autoAuditLimit;
        @Schema(description = "每日提现金额上限")
        private BigDecimal dayMaxAmount;
        @Schema(description = "每周提现金额上限")
        private BigDecimal weekMaxAmount;
        @Schema(description = "每月提现金额上限")
        private BigDecimal monthMaxAmount;
        @Schema(description = "每日提现次数上限")
        private Integer dayMaxCount;
        @Schema(description = "每周提现次数上限")
        private Integer weekMaxCount;
        @Schema(description = "每月提现次数上限")
        private Integer monthMaxCount;
        @Schema(description = "服务费率（%）")
        private BigDecimal serviceRate;
        @Schema(description = "入账冷静期（天）")
        private Integer coolDownDays;
    }
}
