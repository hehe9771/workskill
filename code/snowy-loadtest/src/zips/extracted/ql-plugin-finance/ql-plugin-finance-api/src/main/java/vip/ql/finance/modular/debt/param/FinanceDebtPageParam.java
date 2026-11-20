/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 欠款分页参数
 */
@Getter
@Setter
public class FinanceDebtPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "来源类型")
    private String sourceType;
}
