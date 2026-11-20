/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import vip.ql.pay.api.event.PayRefundSuccessEvent;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderRefund;
import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;
import vip.ql.pay.modular.order.mapper.PayOrderRefundMapper;
import vip.ql.pay.modular.order.service.PayOrderRefundService;

import cn.hutool.core.util.NumberUtil;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单Service接口实现类
 *
 * @author xuyuxiang
 **/
@Service
public class PayOrderRefundServiceImpl extends ServiceImpl<PayOrderRefundMapper, PayOrderRefund> implements PayOrderRefundService {

    private static final int RAW_MAX_LENGTH = 8000;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    /**
     * 创建退款单：同步成功的通道当场发退款成功事件。
     */
    @Override
    public void doCreateOrderRefund(PayOrder payOrder, String tradeNo, String refundNo, String refundUserId,
                                    String refundAccount, String refundAmount, String refundStatus, Date refundTime) {
        PayOrderRefund payOrderRefund = new PayOrderRefund();
        payOrderRefund.setTenantId(StrUtil.blankToDefault(payOrder.getTenantId(), "-1"));
        payOrderRefund.setOrderId(payOrder.getId());
        payOrderRefund.setOutTradeNo(payOrder.getOutTradeNo());
        payOrderRefund.setTradeNo(tradeNo);
        payOrderRefund.setRefundNo(refundNo);
        payOrderRefund.setRefundUserId(refundUserId);
        payOrderRefund.setRefundAccount(refundAccount);
        payOrderRefund.setRefundAmount(refundAmount);
        payOrderRefund.setRefundStatus(refundStatus);
        payOrderRefund.setRefundTime(refundTime);
        this.save(payOrderRefund);
        // 创建即成功的退款（如支付宝同步成功），直接发事件
        if (PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(refundStatus)) {
            eventPublisher.publishEvent(new PayRefundSuccessEvent(this, payOrder.getOutTradeNo(),
                    refundNo, refundAmount, refundTime));
        }
    }

    @Override
    public void insertPending(PayOrder payOrder, String refundNo, String refundAmount, String refundReqRaw) {
        PayOrderRefund refund = new PayOrderRefund();
        refund.setTenantId(StrUtil.blankToDefault(payOrder.getTenantId(), "-1"));
        refund.setOrderId(payOrder.getId());
        refund.setOutTradeNo(payOrder.getOutTradeNo());
        refund.setRefundNo(refundNo);
        refund.setRefundUserId(payOrder.getPayUserId());
        refund.setRefundAmount(refundAmount);
        refund.setRefundStatus(PayOrderRefundStatusEnum.REFUND_PENDING.getValue());
        refund.setRefundReqRaw(truncateRaw(refundReqRaw));
        this.save(refund);
    }

    @Override
    public void updateRequestRaw(String refundNo, String refundReqRaw) {
        this.update(new LambdaUpdateWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getRefundNo, refundNo)
                .set(PayOrderRefund::getRefundReqRaw, truncateRaw(refundReqRaw)));
    }

    @Override
    public void updateChannelResult(String refundNo, String tradeNo, String refundRespRaw,
                                    String refundStatus, Date refundTime) {
        LambdaUpdateWrapper<PayOrderRefund> update = new LambdaUpdateWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getRefundNo, refundNo)
                .set(PayOrderRefund::getTradeNo, tradeNo)
                .set(PayOrderRefund::getRefundRespRaw, truncateRaw(refundRespRaw))
                .set(PayOrderRefund::getRefundStatus, refundStatus)
                .set(PayOrderRefund::getRefundTime, refundTime);
        if (PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(refundStatus)) {
            update.eq(PayOrderRefund::getRefundStatus,
                    PayOrderRefundStatusEnum.REFUND_PENDING.getValue());
        }
        int updated = this.getBaseMapper().update(null, update);
        if (updated == 1) {
            publishSuccessEvent(refundNo, refundStatus, refundTime);
        }
    }

    @Override
    public PayOrderRefund findLatestPendingByOutTradeNo(String outTradeNo) {
        return this.getOne(new LambdaQueryWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getOutTradeNo, outTradeNo)
                .eq(PayOrderRefund::getRefundStatus, PayOrderRefundStatusEnum.REFUND_PENDING.getValue())
                .orderByDesc(PayOrderRefund::getCreateTime)
                .last("LIMIT 1"));
    }

    @Override
    public PayOrderRefund findLatestPendingByOrderId(Long orderId) {
        return this.getOne(new LambdaQueryWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getOrderId, orderId)
                .eq(PayOrderRefund::getRefundStatus, PayOrderRefundStatusEnum.REFUND_PENDING.getValue())
                .orderByDesc(PayOrderRefund::getCreateTime)
                .last("LIMIT 1"));
    }

    @Override
    public BigDecimal sumActiveRefund(Long payOrderId) {
        return this.list(new LambdaQueryWrapper<PayOrderRefund>()
                        .eq(PayOrderRefund::getOrderId, payOrderId)
                        .ne(PayOrderRefund::getRefundStatus, PayOrderRefundStatusEnum.REFUND_FAIL.getValue()))
                .stream()
                .map(PayOrderRefund::getRefundAmount)
                .filter(NumberUtil::isNumber)
                .map(BigDecimal::new)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public PayOrderRefund findByRefundNo(String refundNo) {
        return this.getOne(new LambdaQueryWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getRefundNo, refundNo)
                .last("LIMIT 1"));
    }

    @Override
    public void updateRefundNotify(String refundNo, String refundNotifyRaw, String refundStatus, Date refundTime) {
        LambdaUpdateWrapper<PayOrderRefund> update = new LambdaUpdateWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getRefundNo, refundNo)
                .set(PayOrderRefund::getRefundNotifyRaw, truncateRaw(refundNotifyRaw))
                .set(PayOrderRefund::getRefundStatus, refundStatus)
                .set(PayOrderRefund::getRefundTime, refundTime);
        if (PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(refundStatus)) {
            update.eq(PayOrderRefund::getRefundStatus,
                    PayOrderRefundStatusEnum.REFUND_PENDING.getValue());
        }
        int updated = this.getBaseMapper().update(null, update);
        if (updated == 1) {
            publishSuccessEvent(refundNo, refundStatus, refundTime);
        }
    }

    @Override
    public void updateRefundInfo(String refundNo, String refundStatus, Date refundTime) {
        LambdaUpdateWrapper<PayOrderRefund> update = new LambdaUpdateWrapper<PayOrderRefund>()
                .eq(PayOrderRefund::getRefundNo, refundNo)
                .set(PayOrderRefund::getRefundStatus, refundStatus)
                .set(PayOrderRefund::getRefundTime, refundTime);
        if (PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(refundStatus)) {
            update.eq(PayOrderRefund::getRefundStatus,
                    PayOrderRefundStatusEnum.REFUND_PENDING.getValue());
        }
        int updated = this.getBaseMapper().update(null, update);
        if (updated == 1) {
            publishSuccessEvent(refundNo, refundStatus, refundTime);
        }
    }

    private void publishSuccessEvent(String refundNo, String refundStatus, Date refundTime) {
        if (PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(refundStatus)) {
            PayOrderRefund refund = this.getOne(new LambdaQueryWrapper<PayOrderRefund>()
                    .eq(PayOrderRefund::getRefundNo, refundNo));
            if (ObjectUtil.isNotEmpty(refund)) {
                eventPublisher.publishEvent(new PayRefundSuccessEvent(this, refund.getOutTradeNo(),
                        refund.getRefundNo(), refund.getRefundAmount(), refundTime));
            }
        }
    }

    private String truncateRaw(String raw) {
        return StrUtil.maxLength(StrUtil.blankToDefault(raw, ""), RAW_MAX_LENGTH);
    }
}
