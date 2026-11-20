/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.pay.api.enums.PayStatusEnum;

import java.util.Date;

/**
 * 支付订单只读视图
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class PayOrderInfo {

    @Schema(description = "商户订单号")
    private String outTradeNo;

    @Schema(description = "支付平台订单号")
    private String tradeNo;

    @Schema(description = "订单标题")
    private String subject;

    @Schema(description = "订单金额，单位元")
    private String orderAmount;

    @Schema(description = "实际支付金额，单位元")
    private String payAmount;

    @Schema(description = "付款用户ID。余额退款按这个人退，不按下单人退")
    private String payUserId;

    @Schema(description = "支付平台：ALIPAY / WXPAY")
    private String payPlatform;

    private Long payMerchantId;

    @Schema(description = "对外简化支付状态：UNPAID / PAID / CLOSED / REFUNDED")
    private PayStatusEnum payStatus;

    @Schema(description = "支付完成时间")
    private Date payTime;

    @Schema(description = "是否有退款记录：Y / N")
    private String hasRefund;

    @Schema(description = "已发起且未失败的退款金额合计，单位元")
    private java.math.BigDecimal refundedAmount;

    @Schema(description = "手续费率快照(百分数)")
    private java.math.BigDecimal feeRate;

    @Schema(description = "通道编码")
    private String channelCode;

    @Schema(description = "支付来源")
    private String paySource;

    @Schema(description = "微信交易号，小程序发货管理使用")
    private String wxTransactionId;

    @Schema(description = "第三方流水号")
    private String thirdTradeNo;
}
