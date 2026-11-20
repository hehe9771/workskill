/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务平台资金池Child出参
 */
@Getter
@Setter
public class FinancePlatformPoolChildResult {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "占比百分比")
    private BigDecimal percent;
}
