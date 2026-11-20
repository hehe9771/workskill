/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 区域代理订金配置（省/市/区代固定金额）。
 */
@Getter
@Setter
public class FinanceAgentDepositConfigResult {

    @Schema(description = "省代订金")
    private BigDecimal province;

    @Schema(description = "市代订金")
    private BigDecimal city;

    @Schema(description = "区代订金")
    private BigDecimal district;

    @Schema(description = "冻结期（天）")
    private Integer freezeDays;
}
