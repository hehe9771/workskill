/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.payeechange.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 收款账户变更分页
 */
@Getter
@Setter
public class FinancePayeeChangePageParam {

    @Schema(description = "状态")
    private String status;

    @Schema(description = "用户编号或用户ID")
    private Long userId;

    @Schema(description = "账户类型")
    private String payeeType;
}
