/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import org.springframework.stereotype.Component;
import vip.ql.pay.api.enums.PayPlatformEnum;

/**
 * 汇聚微信支付
 *
 * @author lyq
 */
@Component
public class JoinpayWxPayChannelHandler extends AbstractJoinpayPayChannelHandler {

    @Override
    public String platform() {
        return PayPlatformEnum.JOINPAY_WX.getValue();
    }
}
