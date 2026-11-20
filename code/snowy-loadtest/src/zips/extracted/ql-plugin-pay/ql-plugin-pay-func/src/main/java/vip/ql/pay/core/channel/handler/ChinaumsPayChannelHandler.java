/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import org.springframework.stereotype.Component;
import vip.ql.pay.api.enums.PayPlatformEnum;

/**
 * 银联商务历史平台码，仅服务已落库的 CHINAUMS 订单。
 *
 * @author lyq
 */
@Component
public class ChinaumsPayChannelHandler extends AbstractChinaumsPayChannelHandler {

    @Override
    public String platform() {
        return PayPlatformEnum.CHINAUMS.getValue();
    }
}
