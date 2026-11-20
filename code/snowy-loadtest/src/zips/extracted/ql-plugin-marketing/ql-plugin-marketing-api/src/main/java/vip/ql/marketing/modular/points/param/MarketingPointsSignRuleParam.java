/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 营销积分签到Rule入参
 */
@Getter
@Setter
public class MarketingPointsSignRuleParam {

    @NotNull(message = "天数不能为空")
    @Min(value = 1, message = "天数至少为1")
    @Schema(description = "第几天", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer day;

    @NotNull(message = "积分不能为空")
    @Min(value = 1, message = "积分至少为1")
    @Schema(description = "奖励积分", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer points;
}
