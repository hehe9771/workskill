/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * C端开团参数
 */
@Getter
@Setter
public class MarketingGroupClientOpenParam {

    @Schema(description = "拼团活动ID")
    @NotNull(message = "activityId不能为空")
    private Long activityId;

    @Schema(description = "拼团规格ID")
    @NotNull(message = "groupSkuId不能为空")
    private Long groupSkuId;

    @Schema(description = "购买数量")
    @NotNull(message = "quantity不能为空")
    @Min(value = 1, message = "quantity至少为1")
    private Integer quantity;
}
