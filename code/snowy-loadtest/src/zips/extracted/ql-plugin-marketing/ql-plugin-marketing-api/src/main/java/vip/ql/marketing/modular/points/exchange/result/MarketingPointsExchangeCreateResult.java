/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.exchange.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端积分兑换下单结果
 */
@Getter
@Setter
public class MarketingPointsExchangeCreateResult {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "实扣积分")
    private Integer pointsAmount;

    @Schema(description = "实扣余额（引用模式余额不参与支付，恒为0）")
    private BigDecimal balanceAmount;

    @Schema(description = "实扣充值金（引用模式现金由收银台支付，下单不扣，恒为0）")
    private BigDecimal rechargeCreditAmount;

    @Schema(description = "应付现金金额（引用模式=商品配置的现金金额，由收银台以充值金或支付渠道组合支付）")
    private BigDecimal payAmount;

    @Schema(description = "订单状态 10待支付/20待发货")
    private String orderStatus;

    @Schema(description = "支付状态 10未付/20已付")
    private String payStatus;
}
