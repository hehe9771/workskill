/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 对账差异分页参数
 */
@Getter
@Setter
public class FinanceReconciliationDiffPageParam {

    @Schema(description = "日对账单ID")
    private Long dayId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "差异类型")
    private String diffType;
}
