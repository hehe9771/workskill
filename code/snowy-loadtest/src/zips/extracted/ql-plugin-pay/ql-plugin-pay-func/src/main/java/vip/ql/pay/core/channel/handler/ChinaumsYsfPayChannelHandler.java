/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import org.springframework.stereotype.Component;
import vip.ql.pay.api.enums.PayPlatformEnum;

/**
 * 银联商务云闪付
 *
 * @author lyq
 */
@Component
public class ChinaumsYsfPayChannelHandler extends AbstractChinaumsPayChannelHandler {

    @Override
    public String platform() {
        return PayPlatformEnum.CHINAUMS_YSF.getValue();
    }
}
