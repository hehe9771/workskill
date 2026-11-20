/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务资金Drill角色出参
 */
@Getter
@Setter
public class FinanceFundDrillRoleResult {

    @Schema(description = "角色/身份编码")
    private String roleCode;

    @Schema(description = "角色/身份名称")
    private String roleName;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "人数")
    private Long userCount;

    @Schema(description = "过渡跳转（B期）")
    private String nextPath;
}
