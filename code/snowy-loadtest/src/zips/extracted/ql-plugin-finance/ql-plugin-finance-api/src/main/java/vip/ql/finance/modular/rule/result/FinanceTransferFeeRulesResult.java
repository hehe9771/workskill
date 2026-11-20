/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 转账手续费规则（佣金转余额 / 佣金转补贴券 / 余额互转 / 退款金转余额 / 退款金转充值金 / 退款金提现）。
 */
@Getter
@Setter
public class FinanceTransferFeeRulesResult {
    @Schema(description = "佣金转余额手续费")
    private FinanceTransferFeeItemResult commissionToBalance;
    @Schema(description = "佣金转补贴券手续费")
    private FinanceTransferFeeItemResult commissionToSubsidy;
    @Schema(description = "余额互转手续费")
    private FinanceTransferFeeItemResult balanceTransfer;
    @Schema(description = "退款金转余额手续费")
    private FinanceTransferFeeItemResult refundGoldToBalance;
    @Schema(description = "退款金转充值金限额")
    private FinanceTransferFeeItemResult refundGoldToRecharge;
    @Schema(description = "退款金提现手续费")
    private FinanceTransferFeeItemResult refundGoldWithdraw;
    @Schema(description = "退款金转余额汇率")
    private BigDecimal refundToBalanceRate;
    @Schema(description = "退款金转余额精度")
    private Integer refundToBalanceScale;
    @Schema(description = "退款金转充值金汇率")
    private BigDecimal refundToRechargeRate;
    @Schema(description = "退款金转充值金精度")
    private Integer refundToRechargeScale;
    @Schema(description = "是否开启C端余额转赠/互转")
    private Boolean giftEnabled;
    @Schema(description = "充值金是否可提现")
    private Boolean rechargeCreditWithdrawEnabled;
    @Schema(description = "是否允许余额提现。关闭后 C 端余额、退款金、现金收益和角色佣金不显示提现入口")
    private Boolean balanceWithdrawEnabled;
    @Schema(description = "充值金是否可互转")
    private Boolean rechargeCreditTransferEnabled;
    @Schema(description = "普通用户是否允许佣金转余额。由佣金转余额角色名单是否包含 USER 得出")
    private Boolean commissionToBalanceEnabled;
    @Schema(description = "普通用户是否允许佣金转补贴券。由佣金转补贴券角色名单是否包含 USER 得出")
    private Boolean commissionToSubsidyEnabled;
    @Schema(description = "允许佣金转余额的角色，USER=普通会员，其余为 beneficiaryCode")
    private java.util.List<String> commissionToBalanceRoleCodes;
    @Schema(description = "允许佣金转补贴券的角色，USER=普通会员，其余为 beneficiaryCode")
    private java.util.List<String> commissionToSubsidyRoleCodes;
    @Schema(description = "普通用户佣金是否可转给其他用户，关闭时只能转给自己")
    private Boolean commissionTransferToOthersEnabled;
    @Schema(description = "允许转赠的身份码，USER=普通用户，其余为 beneficiaryCode")
    private java.util.List<String> giftRoleCodes;

    public Boolean rechargeCreditTransferEnabled() {
        return rechargeCreditTransferEnabled;
    }
}
