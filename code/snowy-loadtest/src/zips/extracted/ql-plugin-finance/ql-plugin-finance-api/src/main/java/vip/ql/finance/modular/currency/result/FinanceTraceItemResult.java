/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 资金溯源事件项（统一展示余额流水、角色流水、分润明细、充值记录等异构数据）
 */
@Getter
@Setter
public class FinanceTraceItemResult {

    @Schema(description = "数据来源：balance_log/role_flow/alloc_detail/recharge_order")
    private String source;

    @Schema(description = "事件类型中文")
    private String eventType;

    @Schema(description = "方向：收入/支出")
    private String direction;

    @Schema(description = "金额（正数）")
    private BigDecimal amount;

    @Schema(description = "关联订单号")
    private String orderNo;

    @Schema(description = "描述/摘要")
    private String description;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "支付方式编码（余额流水关联订单时返回，与订单支付方式一致）")
    private String payType;

    @Schema(description = "订单支付金额（余额流水关联订单时返回）")
    private BigDecimal payAmount;

    @Schema(description = "业务时间")
    private Date bizTime;
}
