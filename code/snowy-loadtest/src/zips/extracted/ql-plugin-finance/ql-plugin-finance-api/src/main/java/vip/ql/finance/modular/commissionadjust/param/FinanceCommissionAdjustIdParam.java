/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 佣金补扣ID参数
 */
@Getter
@Setter
public class FinanceCommissionAdjustIdParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;
}
