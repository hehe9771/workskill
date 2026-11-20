/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 财务待办批量标记完成参数
 */
@Getter
@Setter
public class FinanceTodoBatchDoneParam {

    @NotEmpty(message = "id列表不能为空")
    @Schema(description = "待办ID列表")
    private List<Long> ids;
}
