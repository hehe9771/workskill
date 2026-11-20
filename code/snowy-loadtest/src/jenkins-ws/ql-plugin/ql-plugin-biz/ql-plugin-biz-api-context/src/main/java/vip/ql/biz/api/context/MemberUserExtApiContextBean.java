/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.biz.api.MemberUserExtApi;
import vip.ql.biz.api.param.MemberBalanceChangeParam;
import vip.ql.biz.feign.MemberUserExtFeign;

import java.math.BigDecimal;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "memberUserExtApiProvider")
public class MemberUserExtApiContextBean implements MemberUserExtApi {

    private final MemberUserExtFeign memberUserExtFeign;

    @Override
    public void initOnRegister(String userId, String tenantId) {
        memberUserExtFeign.initOnRegister(userId, tenantId);
    }

    @Override
    public void onClientUsersDeleted(int count) {
        memberUserExtFeign.onClientUsersDeleted(count);
    }

    @Override
    public void bindReferrerOnRegister(String userId, String parentUserId) {
        memberUserExtFeign.bindReferrerOnRegister(userId, parentUserId);
    }

    @Override
    public void consumeBalanceForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        MemberBalanceChangeParam param = new MemberBalanceChangeParam();
        param.setUserId(userId);
        param.setAmount(amount);
        param.setOrderId(orderId);
        param.setOrderNo(orderNo);
        param.setRemark(remark);
        memberUserExtFeign.consumeBalanceForOrder(param);
    }

    @Override
    public void refundBalanceForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        refundBalanceForOrder(userId, amount, orderId, orderNo, remark, null);
    }

    @Override
    public void refundBalanceForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark, String bizId) {
        MemberBalanceChangeParam param = new MemberBalanceChangeParam();
        param.setUserId(userId);
        param.setAmount(amount);
        param.setOrderId(orderId);
        param.setOrderNo(orderNo);
        param.setRemark(remark);
        param.setBizId(bizId);
        memberUserExtFeign.refundBalanceForOrder(param);
    }
}
