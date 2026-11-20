/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.notify.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.modular.notify.entity.PayNotifyRecord;
import vip.ql.pay.modular.notify.mapper.PayNotifyRecordMapper;
import vip.ql.pay.modular.notify.service.PayNotifyRecordService;

/**
 * 支付回调审计实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class PayNotifyRecordServiceImpl extends ServiceImpl<PayNotifyRecordMapper, PayNotifyRecord>
        implements PayNotifyRecordService {

    private static final int RAW_MAX = 4000;

    /**
     * 回调审计：落库失败只打日志，不能把渠道回调打成失败。
     */
    @Override
    public void record(String platform, String notifyType, String body, PayChannelNotifyResult result,
                       String handleStatus, String message) {
        try {
            PayNotifyRecord row = new PayNotifyRecord();
            row.setId(IdWorker.getId());
            row.setPlatform(platform);
            row.setNotifyType(notifyType);
            if (result != null) {
                row.setOutTradeNo(result.getOutTradeNo());
                row.setTradeNo(result.getTradeNo());
                row.setNotifyEventId(result.getNotifyEventId());
                row.setVerified(result.isVerified() ? "Y" : "N");
            } else {
                row.setVerified("N");
            }
            row.setHandleStatus(handleStatus);
            row.setMessage(StrUtil.maxLength(message, 500));
            row.setRawBody(StrUtil.maxLength(StrUtil.blankToDefault(body, ""), RAW_MAX));
            this.save(row);
        } catch (Exception e) {
            log.warn("写入支付回调审计失败 platform={} err={}", platform, e.getMessage());
        }
    }
}
