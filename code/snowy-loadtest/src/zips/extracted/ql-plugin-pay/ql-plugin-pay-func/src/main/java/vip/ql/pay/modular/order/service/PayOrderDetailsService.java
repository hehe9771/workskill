/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.pay.modular.order.entity.PayOrderDetails;

import java.util.List;

/**
 * 订单明细Service接口
 *
 * @author yubaoshan
 **/
public interface PayOrderDetailsService extends IService<PayOrderDetails> {

    /**
     * 获取订单明细列表
     *
     * @author yubaoshan
     * @date 2026/6/28 15:42
     */
    List<PayOrderDetails> orderDetailsList(Long orderId);
}
