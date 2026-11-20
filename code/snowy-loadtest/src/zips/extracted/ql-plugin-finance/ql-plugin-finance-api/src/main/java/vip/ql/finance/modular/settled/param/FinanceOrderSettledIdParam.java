/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 结算记录ID参数
 */
@Getter
@Setter
public class FinanceOrderSettledIdParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;
}
