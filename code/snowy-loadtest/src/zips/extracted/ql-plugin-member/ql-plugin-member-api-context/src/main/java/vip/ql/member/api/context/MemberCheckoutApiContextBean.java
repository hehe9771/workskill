/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.param.MemberDepositHoldItem;
import vip.ql.member.api.result.MemberAddressSnapshot;
import vip.ql.member.api.result.MemberCartSnapshot;
import vip.ql.member.feign.MemberCheckoutFeign;

import java.util.List;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "memberCheckoutApiProvider")
public class MemberCheckoutApiContextBean implements MemberCheckoutApi {

    private final MemberCheckoutFeign memberCheckoutFeign;

    @Override
    public MemberAddressSnapshot getAddress(Long addressId) {
        return memberCheckoutFeign.getAddress(addressId);
    }

    @Override
    public List<MemberAddressSnapshot> listAddresses(Long userId) {
        return memberCheckoutFeign.listAddresses(userId);
    }

    @Override
    public MemberCartSnapshot getCart(Long cartId) {
        return memberCheckoutFeign.getCart(cartId);
    }

    @Override
    public void deleteCart(Long cartId) {
        memberCheckoutFeign.deleteCart(cartId);
    }

    @Override
    public void assertCanPay(Long userId) {
        memberCheckoutFeign.assertCanPay(userId);
    }

    @Override
    public void freezeWithdraw(Long userId, String reason) {
        memberCheckoutFeign.freezeWithdraw(userId, reason);
    }

    @Override
    public void assertCanWithdraw(Long userId) {
        memberCheckoutFeign.assertCanWithdraw(userId);
    }

    @Override
    public boolean canPointsExchange(Long userId) {
        return memberCheckoutFeign.canPointsExchange(userId);
    }

    @Override
    public void holdDepositOnOrder(Long userId, List<MemberDepositHoldItem> items) {
        memberCheckoutFeign.holdDepositOnOrder(userId, items);
    }

    @Override
    public void releaseDepositOnAudit(Long userId, Long productId, int returnCount) {
        memberCheckoutFeign.releaseDepositOnAudit(userId, productId, returnCount);
    }

    @Override
    public long countPendingDepositReturns() {
        return memberCheckoutFeign.countPendingDepositReturns();
    }
}
