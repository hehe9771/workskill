/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 营销积分签到配置保存参数
 */
@Getter
@Setter
public class MarketingPointsSignConfigSaveParam {

    @NotBlank(message = "启用状态不能为空")
    @Schema(description = "Y/N", requiredMode = Schema.RequiredMode.REQUIRED)
    private String enabled;

    @NotNull(message = "周期天数不能为空")
    @Min(value = 1, message = "周期至少1天")
    @Schema(description = "周期天数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cycleDays;

    @NotBlank(message = "断签重置不能为空")
    @Schema(description = "断签重置 Y/N", requiredMode = Schema.RequiredMode.REQUIRED)
    private String resetOnBreak;

    @NotEmpty(message = "阶梯规则不能为空")
    @Valid
    @Schema(description = "阶梯规则", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<MarketingPointsSignRuleParam> rules;
}
