/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 银行卡审核
 */
@Getter
@Setter
public class FinanceUserBankCardAuditParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "审核备注")
    private String auditRemark;
}
