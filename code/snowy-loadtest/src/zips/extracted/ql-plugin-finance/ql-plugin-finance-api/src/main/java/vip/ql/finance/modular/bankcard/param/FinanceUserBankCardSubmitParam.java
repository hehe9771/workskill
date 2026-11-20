/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端提交银行卡
 */
@Getter
@Setter
public class FinanceUserBankCardSubmitParam {

    @Schema(description = "已有收款账户ID，修改待审记录时传入")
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
}
