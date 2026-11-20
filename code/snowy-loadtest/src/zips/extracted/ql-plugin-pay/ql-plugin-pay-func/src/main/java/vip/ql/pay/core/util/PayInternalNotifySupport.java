/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.modular.order.entity.PayOrder;

import java.util.Date;

/**
 * 内部同步已支付（余额等）落库通知。
 * 外部回调必须带渠道时间戳；内部同步扣款没有渠道时钟，须打当前秒，否则
 * {@code timestampWithinSkew(null)} 会拒绝，出现已扣款未落库。
 *
 * @author lyq
 */
public final class PayInternalNotifySupport {

    private PayInternalNotifySupport() {
    }

    /**
     * 余额等同步扣款成功后，组装成与渠道回调同结构的通知。
     * 必须带当前秒时间戳，否则 applyPayNotify 的时钟窗口会拒绝。
     */
    public static PayChannelNotifyResult syncPaid(PayOrder payOrder, PayChannelPayResult channelResult,
                                                  PayPrepareParam param) {
        String outTradeNo = payOrder.getOutTradeNo();
        return PayChannelNotifyResult.builder()
                .success(true)
                .verified(true)
                .outTradeNo(outTradeNo)
                .tradeNo(StrUtil.blankToDefault(channelResult.getThirdTradeNo(), outTradeNo))
                .thirdTradeNo(channelResult.getThirdTradeNo())
                .merchantId(StrUtil.blankToDefault(channelResult.getMerchantId(), payOrder.getMerchantId()))
                .channelCode(StrUtil.blankToDefault(channelResult.getChannelCode(), payOrder.getChannelCode()))
                .payPlatform(payOrder.getPayPlatform())
                .payAmount(payOrder.getOrderAmount())
                .payStatus("SUCCESS")
                .payTime(new Date())
                .payUserId(resolvePayerId(payOrder, param))
                .rawBody(channelResult.getRawBody())
                .notifyEventId(outTradeNo + ":SYNC_PAID")
                .notifyTimestamp(PayNotifySecurityUtils.nowEpochSeconds())
                .build();
    }

    /**
     * 内部 SYNC_PAID 缺时间戳时用落库时刻；外部回调缺时间戳仍返回空，由 skew 拒绝。
     */
    public static Long resolveApplyTimestamp(PayChannelNotifyResult result) {
        if (result == null) {
            return null;
        }
        Long ts = result.getNotifyTimestamp();
        if (ts != null && ts > 0) {
            return ts;
        }
        if (isInternalSync(result)) {
            return PayNotifySecurityUtils.nowEpochSeconds();
        }
        return ts;
    }

    public static boolean isInternalSync(PayChannelNotifyResult result) {
        return result != null && StrUtil.endWith(result.getNotifyEventId(), ":SYNC_PAID");
    }

    private static String resolvePayerId(PayOrder payOrder, PayPrepareParam param) {
        if (param != null) {
            return StrUtil.blankToDefault(param.getPayUserId(),
                    StrUtil.blankToDefault(param.getOpenId(), payOrder.getPayUserId()));
        }
        return payOrder.getPayUserId();
    }
}
