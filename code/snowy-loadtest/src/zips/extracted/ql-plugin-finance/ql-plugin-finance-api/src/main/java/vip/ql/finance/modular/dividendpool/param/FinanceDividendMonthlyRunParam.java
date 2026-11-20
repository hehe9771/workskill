/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务DividendMonthlyRun入参
 */
@Getter
@Setter
public class FinanceDividendMonthlyRunParam {

    @Schema(description = "统计月 YYYY-MM，默认上月")
    private String periodMonth;

    @NotBlank(message = "池类型不能为空")
    @Schema(description = "shareholder/cofounder")
    private String poolType;

    @Schema(description = "仅预览不写库")
    private Boolean dryRun;
}
