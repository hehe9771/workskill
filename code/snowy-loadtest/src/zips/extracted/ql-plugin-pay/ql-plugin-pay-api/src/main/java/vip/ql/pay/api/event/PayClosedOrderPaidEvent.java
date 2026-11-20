/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.Date;

/**
 * 关单后仍然到账事件
 * 支付单本地已是关单终态，通道却回调了支付成功时由 pay 插件发布。
 * 这类钱不入业务账，必须原路退回，订阅方负责发起退款。
 *
 * @author lyq
 **/
@Getter
public class PayClosedOrderPaidEvent extends ApplicationEvent {

    /** 商户订单号 */
    private final String outTradeNo;

    /** 支付平台订单号 */
    private final String tradeNo;

    /** 实际到账金额，单位元 */
    private final String payAmount;

    /** 支付平台：ALIPAY / WXPAY */
    private final String payPlatform;

    /** 支付完成时间 */
    private final Date payTime;

    public PayClosedOrderPaidEvent(Object source, String outTradeNo, String tradeNo, String payAmount,
                                   String payPlatform, Date payTime) {
        super(source);
        this.outTradeNo = outTradeNo;
        this.tradeNo = tradeNo;
        this.payAmount = payAmount;
        this.payPlatform = payPlatform;
        this.payTime = payTime;
    }
}
