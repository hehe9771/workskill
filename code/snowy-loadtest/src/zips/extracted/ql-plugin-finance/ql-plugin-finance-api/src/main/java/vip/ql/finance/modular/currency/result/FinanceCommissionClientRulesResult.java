package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.currency.support.CommissionRoleButtonSupport;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;

import java.util.List;

/**
 * C端当前角色的佣金转出开关。
 */
@Getter
@Setter
public class FinanceCommissionClientRulesResult {

    @Schema(description = "是否允许佣金转余额")
    private Boolean toBalanceEnabled;

    @Schema(description = "是否允许佣金转补贴券")
    private Boolean toSubsidyEnabled;

    @Schema(description = "是否允许转给其他用户")
    private Boolean transferToOthersEnabled;

    public static FinanceCommissionClientRulesResult from(FinanceTransferFeeRulesResult rules) {
        return from(rules, CommissionRoleButtonSupport.ORDINARY_MEMBER);
    }

    public static FinanceCommissionClientRulesResult from(FinanceTransferFeeRulesResult rules, String roleCode) {
        FinanceCommissionClientRulesResult result = new FinanceCommissionClientRulesResult();
        result.setToBalanceEnabled(balanceAllowed(rules, roleCode));
        result.setToSubsidyEnabled(subsidyAllowed(rules, roleCode));
        result.setTransferToOthersEnabled(rules != null && Boolean.TRUE.equals(rules.getCommissionTransferToOthersEnabled()));
        return result;
    }

    public static boolean balanceAllowed(FinanceTransferFeeRulesResult rules, String roleCode) {
        if (rules == null) {
            return false;
        }
        List<String> codes = rules.getCommissionToBalanceRoleCodes();
        if (codes == null) {
            return CommissionRoleButtonSupport.ORDINARY_MEMBER.equalsIgnoreCase(roleCode)
                    && Boolean.TRUE.equals(rules.getCommissionToBalanceEnabled());
        }
        return CommissionRoleButtonSupport.allows(codes, roleCode);
    }

    public static boolean subsidyAllowed(FinanceTransferFeeRulesResult rules, String roleCode) {
        if (rules == null) {
            return false;
        }
        List<String> codes = rules.getCommissionToSubsidyRoleCodes();
        if (codes == null) {
            return CommissionRoleButtonSupport.ORDINARY_MEMBER.equalsIgnoreCase(roleCode)
                    && Boolean.TRUE.equals(rules.getCommissionToSubsidyEnabled());
        }
        return CommissionRoleButtonSupport.allows(codes, roleCode);
    }
}
