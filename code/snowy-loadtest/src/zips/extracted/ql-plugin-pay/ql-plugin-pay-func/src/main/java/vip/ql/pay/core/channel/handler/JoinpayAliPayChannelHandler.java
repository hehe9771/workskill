/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import org.springframework.stereotype.Component;
import vip.ql.pay.api.enums.PayPlatformEnum;

/**
 * 汇聚支付宝支付
 *
 * @author lyq
 */
@Component
public class JoinpayAliPayChannelHandler extends AbstractJoinpayPayChannelHandler {

    @Override
    public String platform() {
        return PayPlatformEnum.JOINPAY_ALI.getValue();
    }
}
