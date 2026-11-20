/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.job;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.order.api.OrderApi;
import vip.ql.pay.api.enums.PayStatusEnum;
import vip.ql.pay.core.channel.PayChannelRegistry;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;

import java.util.Date;
import java.util.List;

/**
 * 未支付订单主动查单补偿（对齐线上 LeShuaOrderSearchScheduled）。
 * 默认关闭，通过 ql.pay.compensate.enabled=true 开启。
 *
 * @author lyq
 */
@Slf4j
@Component
public class PayUnpaidOrderCompensateJob {

    private static final String LOCK_KEY = "pay-unpaid-compensate-lock";

    @Value("${ql.pay.compensate.enabled:false}")
    private boolean enabled;

    @Value("${ql.pay.compensate.batch-size:50}")
    private int batchSize;

    @Value("${ql.pay.compensate.minutes-ago:2}")
    private int minutesAgo;

    @Resource
    private PayOrderService payOrderService;

    @Resource
    private PayChannelRegistry payChannelRegistry;

    @Resource
    private CommonCacheOperator commonCacheOperator;

    @Resource
    private OrderApi orderApi;

    @Scheduled(cron = "${ql.pay.compensate.cron:0 */1 * * * ?}")
    public void run() {
        if (!enabled) {
            return;
        }
        if (commonCacheOperator.get(LOCK_KEY) != null) {
            return;
        }
        commonCacheOperator.put(LOCK_KEY, "1", 50);
        try {
            Date before = new Date(System.currentTimeMillis() - minutesAgo * 60_000L);
            List<PayOrder> list = payOrderService.list(new LambdaQueryWrapper<PayOrder>()
                    .and(w -> w.isNull(PayOrder::getPayStatus)
                            .or()
                            .notIn(PayOrder::getPayStatus, "SUCCESS", "TRADE_SUCCESS", "TRADE_FINISHED",
                                    PayOrderPayStatusEnum.TRADE_CLOSED.getValue(), "CLOSED", "PAYERROR"))
                    .isNotNull(PayOrder::getThirdTradeNo)
                    .ne(PayOrder::getThirdTradeNo, "")
                    .le(PayOrder::getCreateTime, before)
                    .orderByAsc(PayOrder::getCreateTime)
                    .last("limit " + Math.max(batchSize, 1)));
            int ok = 0;
            for (PayOrder order : list) {
                try {
                    if (PayStatusEnum.PAID.equals(payOrderService.mapToApiStatus(order))) {
                        continue;
                    }
                    if (StrUtil.isBlank(order.getPayPlatform())) {
                        continue;
                    }
                    payChannelRegistry.getRequired(order.getPayPlatform()).sync(order);
                    PayOrder refreshed = payOrderService.queryByOutTradeNo(order.getOutTradeNo());
                    if (PayStatusEnum.CLOSED.equals(payOrderService.mapToApiStatus(refreshed))) {
                        orderApi.compensateCombinedOnChannelClose(order.getOutTradeNo());
                    }
                    ok++;
                } catch (Exception e) {
                    log.warn("支付查单补偿失败 outTradeNo={} platform={} err={}",
                            order.getOutTradeNo(), order.getPayPlatform(), e.getMessage());
                }
            }
            if (!list.isEmpty()) {
                log.info("支付查单补偿完成 size={} attempted={}", list.size(), ok);
            }
        } finally {
            commonCacheOperator.remove(LOCK_KEY);
        }
    }
}
