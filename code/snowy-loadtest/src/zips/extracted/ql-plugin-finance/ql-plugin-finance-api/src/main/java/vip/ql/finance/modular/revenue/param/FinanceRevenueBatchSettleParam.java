/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 批量确认入账参数
 */
@Getter
@Setter
public class FinanceRevenueBatchSettleParam {

    @NotEmpty(message = "id列表不能为空")
    @Schema(description = "分账明细ID列表")
    private List<Long> ids;

    @Schema(description = "备注")
    private String remark;
}
