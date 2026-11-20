/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 风控预警处理参数
 */
@Getter
@Setter
public class FinanceRiskAlertHandleParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "预警ID")
    private Long id;

    @NotBlank(message = "action不能为空")
    @Schema(description = "操作 HANDLE/IGNORE")
    private String action;

    @Schema(description = "备注")
    private String remark;
}
