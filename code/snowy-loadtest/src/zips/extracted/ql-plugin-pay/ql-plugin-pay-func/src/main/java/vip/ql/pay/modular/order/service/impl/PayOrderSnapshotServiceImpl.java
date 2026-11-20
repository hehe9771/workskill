/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderSnapshot;
import vip.ql.pay.modular.order.mapper.PayOrderSnapshotMapper;
import vip.ql.pay.modular.order.service.PayOrderSnapshotService;

/**
 * 支付成功时把当时的支付方式和通道报文冻下来。
 */
@Service
public class PayOrderSnapshotServiceImpl extends ServiceImpl<PayOrderSnapshotMapper, PayOrderSnapshot>
        implements PayOrderSnapshotService {

    @Override
    public void saveOnPaid(PayOrder payOrder, String notifyRaw) {
        if (payOrder == null || StrUtil.isBlank(payOrder.getOutTradeNo())) {
            return;
        }
        boolean exists = this.exists(new LambdaQueryWrapper<PayOrderSnapshot>()
                .eq(PayOrderSnapshot::getOutTradeNo, payOrder.getOutTradeNo()));
        if (exists) {
            return;
        }
        PayOrderSnapshot snapshot = new PayOrderSnapshot();
        snapshot.setTenantId(payOrder.getTenantId());
        snapshot.setPayOrderId(payOrder.getId());
        snapshot.setOutTradeNo(payOrder.getOutTradeNo());
        snapshot.setPayPlatform(payOrder.getPayPlatform());
        snapshot.setChannelCode(payOrder.getChannelCode());
        snapshot.setPaySource(payOrder.getPaySource());
        snapshot.setMerchantId(payOrder.getMerchantId());
        snapshot.setPayMerchantId(payOrder.getPayMerchantId());
        snapshot.setFeeRate(payOrder.getFeeRate());
        snapshot.setPayAmount(StrUtil.blankToDefault(payOrder.getPayAmount(), payOrder.getOrderAmount()));
        snapshot.setPayTime(payOrder.getPayTime());
        snapshot.setRequestRaw(payOrder.getRequestRaw());
        snapshot.setResponseRaw(payOrder.getPayBody());
        snapshot.setNotifyRaw(notifyRaw);
        try {
            this.save(snapshot);
        } catch (DuplicateKeyException ignored) {
            // 并发回调只保留第一份
        }
    }
}
