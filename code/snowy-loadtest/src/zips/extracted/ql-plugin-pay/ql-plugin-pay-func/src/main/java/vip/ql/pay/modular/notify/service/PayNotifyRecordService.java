/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.notify.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.modular.notify.entity.PayNotifyRecord;

/**
 * 支付回调审计
 *
 * @author lyq
 */
public interface PayNotifyRecordService extends IService<PayNotifyRecord> {

    void record(String platform, String notifyType, String body, PayChannelNotifyResult result,
                String handleStatus, String message);
}
