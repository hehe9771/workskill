/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单维度资金溯源结果
 */
@Getter
@Setter
public class FinanceTraceOrderResult {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "下单用户ID")
    private Long userId;

    @Schema(description = "下单用户编号（CID）")
    private Integer cid;

    @Schema(description = "下单用户昵称")
    private String userName;

    @Schema(description = "支付金额")
    private BigDecimal payAmount;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "商品摘要")
    private String productSummary;

    @Schema(description = "下单时间")
    private Date orderTime;

    @Schema(description = "分润总额")
    private BigDecimal totalAlloc;

    @Schema(description = "溯源事件列表")
    private List<FinanceTraceItemResult> items;
}
