/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderRefund;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单退款Service接口
 *
 * @author xuyuxiang
 **/
public interface PayOrderRefundService extends IService<PayOrderRefund> {

    /**
     * 创建退款
     *
     * @author xuyuxiang
     * @date 2026/6/15 11:15
     */
    void doCreateOrderRefund(PayOrder payOrder, String tradeNo, String refundNo, String refundUserId,
                             String refundAccount, String refundAmount, String refundStatus, Date refundTime);

    /**
     * 通道调用前创建待处理退款申请。
     */
    void insertPending(PayOrder payOrder, String refundNo, String refundAmount, String refundReqRaw);

    /**
     * 按退款单号回写实际通道请求原文。
     */
    void updateRequestRaw(String refundNo, String refundReqRaw);

    /**
     * 按退款单号回写通道调用结果。
     */
    void updateChannelResult(String refundNo, String tradeNo, String refundRespRaw,
                             String refundStatus, Date refundTime);

    /**
     * 查询订单最新的待处理退款申请。
     */
    PayOrderRefund findLatestPendingByOutTradeNo(String outTradeNo);

    PayOrderRefund findLatestPendingByOrderId(Long orderId);

    /** 未失败的退款金额合计。处理中也计入，避免并发再开一笔。 */
    BigDecimal sumActiveRefund(Long payOrderId);

    /**
     * 按退款单号查询退款申请。
     */
    PayOrderRefund findByRefundNo(String refundNo);

    /**
     * 按退款单号回写通道回调结果。
     */
    void updateRefundNotify(String refundNo, String refundNotifyRaw, String refundStatus, Date refundTime);

    /**
     * 更新退款信息
     *
     * @author xuyuxiang
     * @date 2026/7/8 15:15
     */
    void updateRefundInfo(String refundNo, String refundStatus, Date refundTime);
}
