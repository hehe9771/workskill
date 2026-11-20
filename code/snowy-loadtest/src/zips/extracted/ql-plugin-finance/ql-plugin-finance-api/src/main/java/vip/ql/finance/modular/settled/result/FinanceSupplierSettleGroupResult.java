/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 供应商订单结算分组统计结果
 */
@Getter
@Setter
public class FinanceSupplierSettleGroupResult {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "待结算订单数")
    private Long pendingOrderCount;

    @Schema(description = "待结算应结金额")
    private BigDecimal pendingAmount;

    @Schema(description = "已结算订单数")
    private Long settledOrderCount;

    @Schema(description = "已结算业绩金额")
    private BigDecimal settledAmount;

    @Schema(description = "最近结算时间")
    private Date lastSettleTime;
}
