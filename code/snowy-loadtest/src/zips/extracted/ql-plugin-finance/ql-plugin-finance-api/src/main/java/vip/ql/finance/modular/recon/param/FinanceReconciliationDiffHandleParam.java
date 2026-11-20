/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 对账差异处理参数
 */
@Getter
@Setter
public class FinanceReconciliationDiffHandleParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "差异ID")
    private Long id;

    @Schema(description = "处理备注")
    private String remark;
}
