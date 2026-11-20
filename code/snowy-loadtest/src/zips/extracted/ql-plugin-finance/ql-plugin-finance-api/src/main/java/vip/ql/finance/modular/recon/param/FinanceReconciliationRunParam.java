/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 手工执行日终对账参数。
 */
@Getter
@Setter
public class FinanceReconciliationRunParam {
    @Schema(description = "银行实际余额；银行网关未对接时必填")
    private BigDecimal actualBalance;

    @Schema(description = "对账日期；仅支持前7天（不含今天），不传时保持原逻辑")
    private LocalDate reconDate;
}
