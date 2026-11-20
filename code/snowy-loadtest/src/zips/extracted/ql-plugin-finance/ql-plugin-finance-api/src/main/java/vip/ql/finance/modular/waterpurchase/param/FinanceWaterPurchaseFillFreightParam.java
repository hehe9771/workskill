/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.waterpurchase.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务Water购买FillFreight入参
 */
@Getter
@Setter
public class FinanceWaterPurchaseFillFreightParam {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "采购订单ID")
    private Long id;

    @NotNull(message = "运费金额不能为空")
    @Schema(description = "运费金额")
    private BigDecimal freightAmount;

    @Schema(description = "运费备注")
    private String freightRemark;
}
