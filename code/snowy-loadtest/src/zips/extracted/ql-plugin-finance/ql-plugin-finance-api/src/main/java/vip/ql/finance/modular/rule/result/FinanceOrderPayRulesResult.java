/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FinanceOrderPayRulesResult {

    @Schema(description = "是否开启随机立减")
    private Boolean enabled;

    @Schema(description = "立减上限（元）")
    private BigDecimal maxAmount;
}
