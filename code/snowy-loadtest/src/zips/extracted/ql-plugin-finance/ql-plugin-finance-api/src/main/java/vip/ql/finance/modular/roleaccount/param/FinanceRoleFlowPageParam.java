/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色资金流水分页参数
 */
@Getter
@Setter
public class FinanceRoleFlowPageParam {

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "创建时间起")
    private String createTimeStart;

    @Schema(description = "创建时间止")
    private String createTimeEnd;

    /** own：只查当前角色。服务商不传或 all 时汇总本人其他角色流水。 */
    @Schema(description = "流水范围：own 仅本角色，all 汇总")
    private String scope;
}
