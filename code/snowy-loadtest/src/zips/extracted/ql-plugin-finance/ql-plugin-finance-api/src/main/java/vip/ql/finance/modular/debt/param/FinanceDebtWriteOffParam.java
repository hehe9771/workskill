/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 欠款核销参数
 */
@Getter
@Setter
public class FinanceDebtWriteOffParam {

    @Schema(description = "欠款单ID")
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "备注")
    @NotBlank(message = "备注不能为空")
    private String remark;
}
