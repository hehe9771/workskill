/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import org.springframework.stereotype.Component;
import vip.ql.pay.api.enums.PayPlatformEnum;

/**
 * 汇聚支付历史平台码，仅服务已落库的 JOINPAY 订单。
 *
 * @author lyq
 */
@Component
public class JoinpayPayChannelHandler extends AbstractJoinpayPayChannelHandler {

    @Override
    public String platform() {
        return PayPlatformEnum.JOINPAY.getValue();
    }
}
