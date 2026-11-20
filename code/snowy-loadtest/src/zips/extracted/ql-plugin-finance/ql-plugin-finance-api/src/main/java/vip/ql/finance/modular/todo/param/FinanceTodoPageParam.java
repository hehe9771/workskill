/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务待办分页参数
 */
@Getter
@Setter
public class FinanceTodoPageParam {

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "状态 PENDING/DONE")
    private String status;

    @Schema(description = "标题关键词")
    private String title;
}
