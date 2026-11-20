/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.provider;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.biz.api.MemberUserExtApi;
import vip.ql.member.modular.user.service.MemberUserExtService;

/**
 * 会员扩展Api提供者
 *
 * @author lyq
 */
@Component("memberUserExtApiProvider")
public class MemberUserExtApiProvider implements MemberUserExtApi {

    @Resource
    private MemberUserExtService memberUserExtService;

    @Override
    public void initOnRegister(String userId, String tenantId) {
        memberUserExtService.initOnRegister(parseId(userId), tenantId);
    }

    @Override
    public void onClientUsersDeleted(int count) {
        memberUserExtService.onClientUsersDeleted(count);
    }

    @Override
    public void bindReferrerOnRegister(String userId, String parentUserId) {
        memberUserExtService.bindReferrerOnRegister(parseId(userId), parseId(parentUserId));
    }

    @Override
    public void consumeBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark) {
        memberUserExtService.consumeBalanceForOrder(userId, amount, orderId, orderNo, remark);
    }

    @Override
    public void refundBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark) {
        memberUserExtService.refundBalanceForOrder(userId, amount, orderId, orderNo, remark);
    }

    @Override
    public void refundBalanceForOrder(Long userId, java.math.BigDecimal amount, Long orderId, String orderNo, String remark, String bizId) {
        memberUserExtService.refundBalanceForOrder(userId, amount, orderId, orderNo, remark, bizId);
    }

    private static Long parseId(String id) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        return Long.valueOf(id);
    }
}
