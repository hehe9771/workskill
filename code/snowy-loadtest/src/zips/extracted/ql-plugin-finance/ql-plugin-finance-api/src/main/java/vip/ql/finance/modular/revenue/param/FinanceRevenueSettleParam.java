/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 确认入账参数
 */
@Getter
@Setter
public class FinanceRevenueSettleParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "分账明细ID")
    private Long id;

    @Schema(description = "备注")
    private String remark;
}
