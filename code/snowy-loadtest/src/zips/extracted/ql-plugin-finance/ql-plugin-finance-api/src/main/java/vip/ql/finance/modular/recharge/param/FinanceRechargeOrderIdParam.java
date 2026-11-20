/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 充值单ID参数
 */
@Getter
@Setter
public class FinanceRechargeOrderIdParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;
}
