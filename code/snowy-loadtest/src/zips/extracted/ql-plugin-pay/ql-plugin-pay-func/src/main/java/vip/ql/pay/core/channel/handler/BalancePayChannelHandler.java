/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import vip.ql.biz.api.MemberUserExtApi;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceCurrencyConvertApi;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.pay.api.enums.PayPlatformEnum;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.enums.PayYesNoEnum;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 会员余额支付通道：同步扣款，无第三方回调。
 *
 * @author lyq
 */
@Component
public class BalancePayChannelHandler implements PayChannelHandler {

    @Resource
    private MemberUserExtApi memberUserExtApi;

    @Resource
    private FinanceCurrencyConvertApi financeCurrencyConvertApi;

    @Resource
    private OrderApi orderApi;

    @Lazy
    @Resource
    private PayOrderService payOrderService;

    @Resource
    private PayRefundApplyHelper payRefundApplyHelper;

    @Override
    public String platform() {
        return PayPlatformEnum.BALANCE.getValue();
    }

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        BizRef biz = resolveBizRef(payOrder);
        String payerId = resolvePayerId(payOrder, param);
        BigDecimal amount = parseAmount(payOrder.getOrderAmount());
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal quantity = financeCurrencyConvertApi.toCurrencyQty("BALANCE", amount);
            memberUserExtApi.consumeBalanceForOrder(Long.valueOf(payerId), quantity, biz.orderId, biz.orderNo, biz.payRemark());
            payOrder.setBalanceQty(quantity);
            if (!payOrderService.updateById(payOrder)) {
                throw new CommonException("余额支付扣减数量快照保存失败");
            }
        }
        String tradeNo = "BAL" + payOrder.getOutTradeNo();
        return PayChannelPayResult.builder()
                .paid(true)
                .invokeType("BALANCE")
                .thirdTradeNo(tradeNo)
                .rawBody("BALANCE_PAID")
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        throw new UnsupportedOperationException("余额支付为同步扣款，无异步回调");
    }

    @Override
    public void refund(PayOrder payOrder, String refundAmount) {
        BizRef biz = resolveBizRef(payOrder);
        BigDecimal amount = parseAmount(refundAmount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        if (StrUtil.isBlank(biz.refundUserId)) {
            throw new CommonException("余额退款缺少用户ID，outTradeNo={}", payOrder.getOutTradeNo());
        }
        BigDecimal quantity = resolveRefundQuantity(payOrder, amount);
        String remark = biz.refundRemark();
        String reqSnapshot = JSONUtil.createObj()
                .set("userId", biz.refundUserId)
                .set("qty", quantity)
                .set("remark", remark)
                .toString();
        payRefundApplyHelper.refund(payOrder, refundAmount, reqSnapshot, (refundNo, snapshot, persistReq) -> {
            persistReq.accept(snapshot);
            memberUserExtApi.refundBalanceForOrder(Long.valueOf(biz.refundUserId), quantity, biz.orderId,
                    biz.orderNo, remark, refundNo);
            payOrder.setHasRefund(PayYesNoEnum.Y.getValue());
            if (!payOrderService.updateById(payOrder)) {
                throw new CommonException("余额退款标记保存失败，outTradeNo={}", payOrder.getOutTradeNo());
            }
            PayRefundApplyHelper.ChannelRefundResult result = new PayRefundApplyHelper.ChannelRefundResult();
            result.success = true;
            result.tradeNo = "BAL" + payOrder.getOutTradeNo();
            result.respRaw = "BALANCE_REFUNDED";
            return result;
        });
    }

    @Override
    public void close(PayOrder payOrder) {
        // 未扣款即可关单，无外部通道
    }

    @Override
    public void sync(PayOrder payOrder) {
        // 同步通道，状态以库为准
    }

    private String resolvePayerId(PayOrder payOrder, PayPrepareParam param) {
        String payerId = null;
        if (param != null) {
            payerId = StrUtil.blankToDefault(param.getPayUserId(), param.getOpenId());
        }
        if (StrUtil.isBlank(payerId)) {
            payerId = payOrder.getPayUserId();
        }
        if (StrUtil.isBlank(payerId)) {
            throw new CommonException("余额支付缺少支付用户ID");
        }
        return payerId;
    }

    /**
     * 商城订单优先；代理订金等非 shop_order 业务用 payAccount/outTradeNo 记账。
     */
    private BizRef resolveBizRef(PayOrder payOrder) {
        ShopOrder shopOrder = resolveShopOrder(payOrder);
        if (ObjectUtil.isNotEmpty(shopOrder)) {
            String refundUserId = StrUtil.blankToDefault(payOrder.getPayUserId(), String.valueOf(shopOrder.getUserId()));
            return new BizRef(shopOrder.getId(), shopOrder.getOrderNo(), refundUserId, true, null);
        }
        String orderIdRaw = StrUtil.blankToDefault(payOrder.getPayAccount(), payOrder.getOutTradeNo());
        String orderNo = payOrder.getOutTradeNo();
        if (StrUtil.hasBlank(orderIdRaw, orderNo)) {
            throw new CommonException("余额支付关联业务订单不存在，outTradeNo={}", payOrder.getOutTradeNo());
        }
        Long orderId;
        try {
            orderId = Long.valueOf(orderIdRaw);
        } catch (NumberFormatException e) {
            throw new CommonException("余额支付业务订单ID无效，outTradeNo={}", payOrder.getOutTradeNo());
        }
        return new BizRef(orderId, orderNo, payOrder.getPayUserId(), false, payOrder.getSubject());
    }

    private ShopOrder resolveShopOrder(PayOrder payOrder) {
        // create 时可把 bizOrderId 写在 payAccount 字段
        if (StrUtil.isNotBlank(payOrder.getPayAccount())) {
            ShopOrder byId = null;
            try {
                byId = orderApi.getById(Long.valueOf(payOrder.getPayAccount()));
            } catch (NumberFormatException ignored) {
                byId = null;
            }
            if (ObjectUtil.isNotEmpty(byId)) {
                return byId;
            }
        }
        String outTradeNo = payOrder.getOutTradeNo();
        ShopOrder byNo = orderApi.getByOrderNo(outTradeNo);
        if (ObjectUtil.isNotEmpty(byNo)) {
            return byNo;
        }
        // outTradeNo 可能为 orderNo-BALANCE
        int idx = outTradeNo.lastIndexOf('-');
        if (idx > 0) {
            return orderApi.getByOrderNo(outTradeNo.substring(0, idx));
        }
        return null;
    }

    private BigDecimal resolveRefundQuantity(PayOrder payOrder, BigDecimal refundAmount) {
        BigDecimal paidAmount = parseAmount(payOrder.getOrderAmount());
        BigDecimal deductedQty = ObjectUtil.defaultIfNull(payOrder.getBalanceQty(), paidAmount);
        if (paidAmount.compareTo(BigDecimal.ZERO) <= 0 || refundAmount.compareTo(paidAmount) >= 0) {
            return deductedQty;
        }
        return deductedQty.multiply(refundAmount).divide(paidAmount, 8, RoundingMode.HALF_UP);
    }

    private static BigDecimal parseAmount(String amount) {
        try {
            return new BigDecimal(StrUtil.blankToDefault(amount, "0"));
        } catch (NumberFormatException e) {
            throw new CommonException("支付金额无效：{}", amount);
        }
    }

    private static final class BizRef {
        private final Long orderId;
        private final String orderNo;
        private final String refundUserId;
        private final boolean shopOrder;
        private final String subject;

        private BizRef(Long orderId, String orderNo, String refundUserId, boolean shopOrder, String subject) {
            this.orderId = orderId;
            this.orderNo = orderNo;
            this.refundUserId = refundUserId;
            this.shopOrder = shopOrder;
            this.subject = subject;
        }

        private String payRemark() {
            if (shopOrder) {
                return "订单支付-" + orderNo;
            }
            return StrUtil.blankToDefault(subject, "余额支付-" + orderNo);
        }

        private String refundRemark() {
            if (shopOrder) {
                return "订单退款-" + orderNo;
            }
            return "余额退款-" + orderNo;
        }
    }
}
