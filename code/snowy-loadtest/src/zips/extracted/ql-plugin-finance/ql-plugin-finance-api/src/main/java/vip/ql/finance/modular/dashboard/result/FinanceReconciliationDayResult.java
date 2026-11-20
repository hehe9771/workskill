/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务Reconciliation日出参
 */
@Getter
@Setter
public class FinanceReconciliationDayResult {

    @Schema(description = "日期")
    private String date;

    @Schema(description = "系统余额")
    private BigDecimal sysBalance;

    @Schema(description = "当日净流入")
    private BigDecimal netFlow;

    @Schema(description = "差额")
    private BigDecimal diff;

    @Schema(description = "状态 balanced/unbalanced")
    private String status;

    @Schema(description = "对账时间")
    private String time;
}
