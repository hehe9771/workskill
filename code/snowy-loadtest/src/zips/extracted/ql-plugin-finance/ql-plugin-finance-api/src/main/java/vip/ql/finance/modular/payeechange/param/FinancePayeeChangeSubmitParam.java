/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.payeechange.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 提交收款账户变更
 */
@Getter
@Setter
public class FinancePayeeChangeSubmitParam {

    @Schema(description = "用户ID")
    private Long userId;
    @Schema(description = "账户类型")
    private String payeeType;
    @Schema(description = "收款账户ID")
    private String payeeId;
    @Schema(description = "原户名")
    private String oldAccountName;
    @Schema(description = "原账号")
    private String oldAccountNo;
    @Schema(description = "原开户银行")
    private String oldBankName;
    @Schema(description = "新户名")
    private String accountName;
    @Schema(description = "新账号")
    private String accountNo;
    @Schema(description = "新开户银行")
    private String bankName;
    @Schema(description = "新开户支行")
    private String branchName;
}
