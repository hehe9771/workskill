/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.pay.modular.order.entity.PayOrderDetails;
import vip.ql.pay.modular.order.mapper.PayOrderDetailsMapper;
import vip.ql.pay.modular.order.service.PayOrderDetailsService;

import java.util.List;

/**
 * 订单明细Service接口实现类
 *
 * @author yubaoshan
 **/
@Service
public class PayOrderDetailsServiceImpl extends ServiceImpl<PayOrderDetailsMapper, PayOrderDetails> implements PayOrderDetailsService {

    @Override
    public List<PayOrderDetails> orderDetailsList(Long orderId) {
        return this.list(new LambdaQueryWrapper<PayOrderDetails>().eq(PayOrderDetails::getOrderId, orderId));
    }
}
