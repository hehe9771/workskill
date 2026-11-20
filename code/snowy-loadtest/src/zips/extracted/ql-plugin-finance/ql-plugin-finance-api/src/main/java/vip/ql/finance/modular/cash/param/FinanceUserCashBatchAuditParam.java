/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 批量提现审核参数
 */
@Getter
@Setter
public class FinanceUserCashBatchAuditParam {

    @NotEmpty(message = "id列表不能为空")
    @Schema(description = "提现申请ID列表")
    private List<Long> ids;

    @Schema(description = "审核备注")
    private String auditRemark;
}
