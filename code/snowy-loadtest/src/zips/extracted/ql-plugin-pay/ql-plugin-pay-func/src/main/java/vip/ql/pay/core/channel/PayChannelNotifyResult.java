/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel;

import lombok.Builder;
import lombok.Getter;

import java.util.Date;

/**
 * 通道回调解析结果
 */
@Getter
@Builder
public class PayChannelNotifyResult {

    /** 商户单号 */
    private String outTradeNo;

    /** 我方退款单号 */
    private String refundNo;

    /** 通道侧单号 */
    private String tradeNo;

    /** 通道跟踪号 */
    private String thirdTradeNo;

    /** 是否支付成功 */
    private boolean success;

    /**
     * 签名是否已通过校验。默认 false（失败关闭）：Handler 验签通过后必须显式置 true。
     */
    @Builder.Default
    private boolean verified = false;

    /** 验签失败等原因说明 */
    private String verifyMessage;

    /** 回调中的商户号（用于与本地 pay_order.merchantId 比对） */
    private String merchantId;

    /** 通道编码 */
    private String channelCode;

    /** 支付平台编码 */
    private String payPlatform;

    /** 支付金额（元） */
    private String payAmount;

    /** 买家标识 */
    private String payUserId;

    /** 支付时间 */
    private Date payTime;

    /** 原始报文 */
    private String rawBody;

    /** 映射到 pay_order.pay_status 的原生状态 */
    private String payStatus;

    /**
     * 反重放事件 ID（建议 channel+第三方单号+状态）；为空时由服务层用 outTradeNo+tradeNo 兜底
     */
    private String notifyEventId;

    /** 回调时间戳（秒）。外部回调必填；内部 SYNC_PAID 由构造器打当前秒 */
    private Long notifyTimestamp;
}
