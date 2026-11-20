/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务资金Drill订单出参
 */
@Getter
@Setter
public class FinanceFundDrillOrderResult {

    @Schema(description = "业务单号")
    private String orderNo;

    @Schema(description = "业务时间")
    private Date bizTime;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "订单分类：商城订单/业务订单")
    private String orderCategory;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "分配/入账金额")
    private BigDecimal allocAmount;
}
