/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderSnapshot;

/**
 * 支付成功快照
 */
public interface PayOrderSnapshotService extends IService<PayOrderSnapshot> {

    /**
     * 同一商户单号只写一次。已存在则跳过。
     */
    void saveOnPaid(PayOrder payOrder, String notifyRaw);
}
