package vip.ql.pay.modular.wx.support;

import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;

/**
 * 微信退款状态到本地退款状态。只有 SUCCESS 算成功。
 */
public final class WxRefundStatusMapper {

    private WxRefundStatusMapper() {
    }

    public static String map(String wxStatus) {
        if ("SUCCESS".equals(wxStatus)) {
            return PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue();
        }
        if ("PROCESSING".equals(wxStatus)) {
            return PayOrderRefundStatusEnum.REFUND_PENDING.getValue();
        }
        return PayOrderRefundStatusEnum.REFUND_FAIL.getValue();
    }
}
