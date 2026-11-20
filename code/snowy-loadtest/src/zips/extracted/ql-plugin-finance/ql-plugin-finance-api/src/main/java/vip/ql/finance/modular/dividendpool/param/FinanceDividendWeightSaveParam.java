/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务DividendWeight保存参数
 */
@Getter
@Setter
public class FinanceDividendWeightSaveParam {

    @NotBlank(message = "池类型不能为空")
    @Schema(description = "shareholder/cofounder")
    private String poolType;

    @NotNull(message = "团队占比不能为空")
    private BigDecimal teamRatio;

    @NotNull(message = "直推占比不能为空")
    private BigDecimal directRatio;

    private String enabled;

    private String remark;
}
