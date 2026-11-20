/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderRefund;
import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderRefundService;

import java.util.Date;
import java.util.function.Consumer;

/**
 * 退款申请落库与通道调用时序助手。
 */
@Component
public class PayRefundApplyHelper {

    private static final int RAW_MAX_LENGTH = 8000;

    @Resource
    private PayOrderRefundService payOrderRefundService;

    public void refund(PayOrder order, String refundAmount, ChannelRefundInvoker invoker) {
        refund(order, refundAmount, null, invoker);
    }

    public void refund(PayOrder order, String refundAmount, String reqSnapshot, ChannelRefundInvoker invoker) {
        String forced = PayRefundNoHolder.get();
        String refundNo = StrUtil.isNotBlank(forced) ? forced.trim() : String.valueOf(IdWorker.getId());
        PayOrderRefund existing = payOrderRefundService.findByRefundNo(refundNo);
        if (existing != null
                && PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(existing.getRefundStatus())) {
            return;
        }
        String snapshot = StrUtil.isNotBlank(reqSnapshot)
                ? truncateRaw(reqSnapshot)
                : truncateRaw(JSONUtil.createObj()
                .set("outTradeNo", order.getOutTradeNo())
                .set("refundNo", refundNo)
                .set("refundAmount", refundAmount)
                .toString());
        if (existing == null) {
            payOrderRefundService.insertPending(order, refundNo, refundAmount, snapshot);
        }
        Consumer<String> persistReq = raw -> payOrderRefundService.updateRequestRaw(refundNo, truncateRaw(raw));
        ChannelRefundResult result;
        try {
            result = invoker.invoke(refundNo, snapshot, persistReq);
        } catch (Exception e) {
            payOrderRefundService.updateChannelResult(refundNo, null,
                    truncateRaw(e.toString()),
                    PayOrderRefundStatusEnum.REFUND_FAIL.getValue(), new Date());
            if (e instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new RuntimeException(e);
        }
        boolean success = result != null && result.success;
        boolean pending = result != null && result.pending;
        if (result != null && StrUtil.isNotBlank(result.reqRaw)) {
            payOrderRefundService.updateRequestRaw(refundNo, truncateRaw(result.reqRaw));
        }
        String status = success
                ? PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue()
                : pending
                ? PayOrderRefundStatusEnum.REFUND_PENDING.getValue()
                : PayOrderRefundStatusEnum.REFUND_FAIL.getValue();
        payOrderRefundService.updateChannelResult(refundNo,
                result == null ? null : result.tradeNo,
                truncateRaw(result == null ? "" : result.respRaw),
                status, new Date());
    }

    private String truncateRaw(String raw) {
        return StrUtil.maxLength(StrUtil.blankToDefault(raw, ""), RAW_MAX_LENGTH);
    }

    @FunctionalInterface
    public interface ChannelRefundInvoker {
        ChannelRefundResult invoke(String refundNo, String fallbackSnapshot, Consumer<String> persistReq)
                throws Exception;
    }

    public static class ChannelRefundResult {
        public String tradeNo;
        public String reqRaw;
        public String respRaw;
        public boolean success;
        public boolean pending;
    }
}
