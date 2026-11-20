/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端银行卡
 */
@Getter
@Setter
public class FinanceUserBankCardClientResult {

    @Schema(description = "收款账户ID")
    private String id;

    @Schema(description = "持卡人")
    private String accountName;

    @Schema(description = "开户银行")
    private String bankName;

    @Schema(description = "银行卡号")
    private String accountNo;

    @Schema(description = "开户支行")
    private String branchName;

    @Schema(description = "是否默认")
    private Boolean isDefault;

    @Schema(description = "审核状态")
    private String auditStatus;

    @Schema(description = "审核状态名称")
    private String auditStatusLabel;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "变更审核状态，PENDING 表示仍使用原卡")
    private String changeStatus;
}
