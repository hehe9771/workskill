/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务资金池明细出参
 */
@Getter
@Setter
public class FinancePoolItemResult {

    @Schema(description = "池标识")
    private String key;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "跳转路径")
    private String path;

    @Schema(description = "子项")
    private List<FinancePlatformPoolChildResult> children;
}
