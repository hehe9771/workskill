/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 佣金补扣分页参数
 */
@Getter
@Setter
public class FinanceCommissionAdjustPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "方向 ADD/DEDUCT")
    private String direction;

    @Schema(description = "订单号")
    private String orderNo;
}
