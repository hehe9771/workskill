/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 区域代理订金申请 ID 参数
 */
@Getter
@Setter
public class FinanceAgentDepositIdParam {

    @Schema(description = "biz_role 主键")
    @NotNull(message = "id不能为空")
    private Long id;
}
