/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务待办标记完成参数
 */
@Getter
@Setter
public class FinanceTodoDoneParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "待办ID")
    private Long id;
}
