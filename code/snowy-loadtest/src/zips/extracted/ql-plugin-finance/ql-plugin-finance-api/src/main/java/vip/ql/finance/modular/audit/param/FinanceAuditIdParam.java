/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.audit.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 审计详情参数
 */
@Getter
@Setter
public class FinanceAuditIdParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "日志ID")
    private String id;
}
