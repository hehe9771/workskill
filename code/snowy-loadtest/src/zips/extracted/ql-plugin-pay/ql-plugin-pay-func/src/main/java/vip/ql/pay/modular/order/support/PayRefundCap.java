package vip.ql.pay.modular.order.support;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import vip.ql.common.exception.CommonException;

import java.math.BigDecimal;

/**
 * 支付单退款上限与渠道退款单号。
 */
public final class PayRefundCap {

    private PayRefundCap() {
    }

    public static void assertWithinPaid(BigDecimal paid, BigDecimal activeRefunded, BigDecimal requested) {
        if (requested == null || requested.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("退款金额无效");
        }
        BigDecimal base = paid == null ? BigDecimal.ZERO : paid;
        BigDecimal used = activeRefunded == null ? BigDecimal.ZERO : activeRefunded;
        if (used.add(requested).compareTo(base) > 0) {
            throw new CommonException("退款金额超过剩余可退金额");
        }
    }

    /**
     * 已有处理中的退款时只允许重试这一笔。没有处理中的单时，空单号才新生成。
     */
    public static String resolveOutRefundNo(String requested, String pendingRefundNo) {
        if (StrUtil.isNotBlank(pendingRefundNo)) {
            if (StrUtil.isBlank(requested) || pendingRefundNo.equals(requested.trim())) {
                return pendingRefundNo;
            }
            throw new CommonException("存在处理中的退款，请先完成或关闭后再开新退款");
        }
        if (StrUtil.isBlank(requested)) {
            return String.valueOf(IdWorker.getId());
        }
        return requested.trim();
    }
}
