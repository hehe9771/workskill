/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.waterpurchase.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务Water购买Settle入参
 */
@Getter
@Setter
public class FinanceWaterPurchaseSettleParam {

    @Schema(description = "采购订单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;
}
