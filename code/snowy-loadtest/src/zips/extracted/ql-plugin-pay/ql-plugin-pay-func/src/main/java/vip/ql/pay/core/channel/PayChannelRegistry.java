/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 支付通道注册表
 *
 * @author lyq
 */
@Component
public class PayChannelRegistry {

    private final List<PayChannelHandler> handlers;
    private final Map<String, PayChannelHandler> handlerMap = new HashMap<>();

    public PayChannelRegistry(List<PayChannelHandler> handlers) {
        this.handlers = handlers;
    }

    @PostConstruct
    public void init() {
        for (PayChannelHandler handler : handlers) {
            handlerMap.put(handler.platform(), handler);
        }
    }

    public PayChannelHandler getRequired(String platform) {
        PayChannelHandler handler = handlerMap.get(platform);
        if (handler == null) {
            throw new CommonException("未注册的支付通道：{}", platform);
        }
        return handler;
    }

    public boolean supports(String platform) {
        return handlerMap.containsKey(platform);
    }
}
