/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务Trend出参
 */
@Getter
@Setter
public class FinanceTrendResult {

    @Schema(description = "月份标签")
    private List<String> labels;

    @Schema(description = "平台总资金趋势")
    private List<BigDecimal> totalFund;

    @Schema(description = "累计提现趋势")
    private List<BigDecimal> withdraw;
}
