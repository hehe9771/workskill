/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 转账限额配置。
 */
@Getter
@Setter
public class FinanceTransferLimitRulesResult {
    @Schema(description = "单笔转账上限")
    private BigDecimal singleLimit;
    @Schema(description = "日累计上限")
    private BigDecimal dailyLimit;
    @Schema(description = "月累计上限")
    private BigDecimal monthlyLimit;
}
