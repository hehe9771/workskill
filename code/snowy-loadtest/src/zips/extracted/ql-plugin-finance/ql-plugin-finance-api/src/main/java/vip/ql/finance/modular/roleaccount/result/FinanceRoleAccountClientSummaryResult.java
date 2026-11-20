/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务角色AccountC端汇总出参
 */
@Getter
@Setter
@Schema(description = "角色门户钱包摘要公开信息")
public class FinanceRoleAccountClientSummaryResult {

    private Long roleId;
    private String beneficiaryCode;
    private String roleCategory;
    private BigDecimal balance;
    private BigDecimal frozenBalance;
    private BigDecimal totalEarned;
    private BigDecimal serviceRate;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private BigDecimal dailyMaxAmount;
    private Boolean selfPayoutAllowed;

    public static FinanceRoleAccountClientSummaryResult from(FinanceRoleAccountSummaryResult source) {
        FinanceRoleAccountClientSummaryResult result = new FinanceRoleAccountClientSummaryResult();
        result.setRoleId(source.getRoleId());
        result.setBeneficiaryCode(source.getBeneficiaryCode());
        result.setRoleCategory(source.getRoleCategory());
        result.setBalance(source.getBalance());
        result.setFrozenBalance(source.getFrozenBalance());
        result.setTotalEarned(source.getTotalEarned());
        result.setServiceRate(source.getServiceRate());
        result.setMinAmount(source.getMinAmount());
        result.setMaxAmount(source.getMaxAmount());
        result.setDailyMaxAmount(source.getDailyMaxAmount());
        result.setSelfPayoutAllowed(source.getSelfPayoutAllowed());
        return result;
    }
}
