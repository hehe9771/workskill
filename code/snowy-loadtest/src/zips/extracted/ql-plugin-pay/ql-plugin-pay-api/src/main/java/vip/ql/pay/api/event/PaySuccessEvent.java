/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.Date;

/**
 * 支付成功事件
 * 当订单状态从未支付变更为已支付时由 pay 插件发布。
 * 业务方使用 @EventListener 订阅，通过 outTradeNo 关联自有业务单。
 *
 * @author yubaoshan
 **/
@Getter
public class PaySuccessEvent extends ApplicationEvent {

    /** 商户订单号（与业务方业务单的关联键） */
    private final String outTradeNo;

    /** 支付平台订单号 */
    private final String tradeNo;

    /** 实际支付金额，单位元 */
    private final String payAmount;

    /** 支付平台：ALIPAY / WXPAY */
    private final String payPlatform;

    /** 支付完成时间 */
    private final Date payTime;

    private final boolean internalSync;

    public PaySuccessEvent(Object source, String outTradeNo, String tradeNo, String payAmount,
                           String payPlatform, Date payTime) {
        this(source, outTradeNo, tradeNo, payAmount, payPlatform, payTime, false);
    }

    public PaySuccessEvent(Object source, String outTradeNo, String tradeNo, String payAmount,
                           String payPlatform, Date payTime, boolean internalSync) {
        super(source);
        this.outTradeNo = outTradeNo;
        this.tradeNo = tradeNo;
        this.payAmount = payAmount;
        this.payPlatform = payPlatform;
        this.payTime = payTime;
        this.internalSync = internalSync;
    }
}
