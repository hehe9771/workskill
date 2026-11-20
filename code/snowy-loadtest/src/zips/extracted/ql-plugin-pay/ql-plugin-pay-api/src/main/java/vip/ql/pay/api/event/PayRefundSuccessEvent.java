/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.Date;

/**
 * 退款成功事件
 * 当退款状态变更为成功时由 pay 插件发布。
 *
 * @author yubaoshan
 **/
@Getter
public class PayRefundSuccessEvent extends ApplicationEvent {

    /** 商户订单号 */
    private final String outTradeNo;

    /** 商户退款单号 */
    private final String refundNo;

    /** 退款金额，单位元 */
    private final String refundAmount;

    /** 退款完成时间 */
    private final Date refundTime;

    public PayRefundSuccessEvent(Object source, String outTradeNo, String refundNo, String refundAmount, Date refundTime) {
        super(source);
        this.outTradeNo = outTradeNo;
        this.refundNo = refundNo;
        this.refundAmount = refundAmount;
        this.refundTime = refundTime;
    }
}
