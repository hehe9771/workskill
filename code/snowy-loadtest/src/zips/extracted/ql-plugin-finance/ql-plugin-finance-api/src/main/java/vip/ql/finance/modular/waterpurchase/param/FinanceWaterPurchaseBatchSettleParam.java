/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.waterpurchase.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 财务Water购买批量Settle入参
 */
@Getter
@Setter
public class FinanceWaterPurchaseBatchSettleParam {

    @NotEmpty(message = "id列表不能为空")
    @Schema(description = "采购订单ID列表")
    private List<Long> ids;
}
