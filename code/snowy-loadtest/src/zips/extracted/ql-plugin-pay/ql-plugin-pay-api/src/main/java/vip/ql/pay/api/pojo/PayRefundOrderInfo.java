/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 支付单退款只读视图，供跨服务对账判断退款是否已到账。
 *
 * @author lyq
 **/
@Getter
@Setter
public class PayRefundOrderInfo {

    @Schema(description = "商户退款单号")
    private String refundNo;

    @Schema(description = "商户订单号")
    private String outTradeNo;

    @Schema(description = "退款金额，单位元")
    private String refundAmount;

    @Schema(description = "退款状态：REFUND_PENDING / REFUND_SUCCESS / REFUND_FAIL")
    private String refundStatus;

    @Schema(description = "最近一次渠道状态时间")
    private Date refundTime;

    @Schema(description = "退款记录创建时间")
    private Date createTime;
}
