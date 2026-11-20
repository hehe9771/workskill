/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.waterpurchase.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 财务Water购买批量FillFreight入参
 */
@Getter
@Setter
public class FinanceWaterPurchaseBatchFillFreightParam {

    @NotEmpty(message = "运费明细不能为空")
    @Valid
    @Schema(description = "运费明细列表")
    private List<FinanceWaterPurchaseFillFreightParam> items;
}
