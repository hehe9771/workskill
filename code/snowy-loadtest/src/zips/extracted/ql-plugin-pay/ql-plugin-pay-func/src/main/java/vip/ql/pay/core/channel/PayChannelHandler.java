/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel;

import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.modular.order.entity.PayOrder;

/**
 * 支付通道处理器 SPI
 *
 * @author lyq
 */
public interface PayChannelHandler {

    /**
     * 支持的支付平台编码（PayPlatformEnum.value）
     */
    String platform();

    /**
     * 调起支付
     */
    PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param);

    /**
     * 解析支付回调，返回业务侧需要落库的结果
     */
    PayChannelNotifyResult parseNotify(String body);

    /**
     * 解析带 Authorization 头的支付回调。
     */
    default PayChannelNotifyResult parseNotifyWithAuthorization(String body, String authorization) {
        return parseNotify(body);
    }

    /**
     * 发起退款
     */
    default void refund(PayOrder payOrder, String refundAmount) {
        throw new UnsupportedOperationException(platform() + " 暂不支持退款");
    }

    /**
     * 解析退款回调
     */
    default PayChannelNotifyResult parseRefundNotify(String body) {
        throw new UnsupportedOperationException(platform() + " 暂不支持退款回调");
    }

    /**
     * 解析带 Authorization 头的退款回调。
     */
    default PayChannelNotifyResult parseRefundNotifyWithAuthorization(String body, String authorization) {
        return parseRefundNotify(body);
    }

    /**
     * 关闭未支付订单
     */
    default void close(PayOrder payOrder) {
        throw new UnsupportedOperationException(platform() + " 暂不支持关单");
    }

    /**
     * 主动查询并同步状态到 payOrder（实现方可直接更新 DB）
     */
    default void sync(PayOrder payOrder) {
        // 默认无主动查询能力
    }

    /**
     * 支付回调成功时返回给通道方的应答文
     */
    default String notifySuccessResponse() {
        return "success";
    }

    /**
     * 支付回调失败应答
     */
    default String notifyFailResponse() {
        return "fail";
    }
}
