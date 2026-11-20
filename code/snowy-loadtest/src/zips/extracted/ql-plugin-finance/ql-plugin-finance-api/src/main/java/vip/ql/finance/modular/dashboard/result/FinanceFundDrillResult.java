/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务资金Drill出参
 */
@Getter
@Setter
public class FinanceFundDrillResult {

    @Schema(description = "池标识")
    private String poolKey;

    @Schema(description = "池名称")
    private String poolName;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "池总额")
    private BigDecimal total;

    @Schema(description = "角色/身份分布")
    private List<FinanceFundDrillRoleResult> roles;
}
