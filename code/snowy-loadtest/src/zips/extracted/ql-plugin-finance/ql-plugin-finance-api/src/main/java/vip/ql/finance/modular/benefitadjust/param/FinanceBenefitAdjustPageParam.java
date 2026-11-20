/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.benefitadjust.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 权益调整分页参数
 */
@Getter
@Setter
public class FinanceBenefitAdjustPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "方向 ADD/DEDUCT")
    private String direction;

    @Schema(description = "权益类型")
    private String benefitType;
}
