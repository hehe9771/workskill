/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.param.MemberDepositHoldItem;
import vip.ql.member.api.result.MemberAddressSnapshot;
import vip.ql.member.api.result.MemberCartSnapshot;
import vip.ql.member.feign.MemberCheckoutFeign;

import java.util.List;

@RestController
public class MemberCheckoutFeignProvider implements MemberCheckoutFeign {

    @Resource(name = "memberCheckoutApiProvider")
    private MemberCheckoutApi memberCheckoutApi;

    @Override
    public MemberAddressSnapshot getAddress(Long addressId) {
        return memberCheckoutApi.getAddress(addressId);
    }

    @Override
    public List<MemberAddressSnapshot> listAddresses(Long userId) {
        return memberCheckoutApi.listAddresses(userId);
    }

    @Override
    public MemberCartSnapshot getCart(Long cartId) {
        return memberCheckoutApi.getCart(cartId);
    }

    @Override
    public void deleteCart(Long cartId) {
        memberCheckoutApi.deleteCart(cartId);
    }

    @Override
    public void assertCanPay(Long userId) {
        memberCheckoutApi.assertCanPay(userId);
    }

    @Override
    public void freezeWithdraw(Long userId, String reason) {
        memberCheckoutApi.freezeWithdraw(userId, reason);
    }

    @Override
    public void assertCanWithdraw(Long userId) {
        memberCheckoutApi.assertCanWithdraw(userId);
    }

    @Override
    public boolean canPointsExchange(Long userId) {
        return memberCheckoutApi.canPointsExchange(userId);
    }

    @Override
    public void holdDepositOnOrder(Long userId, List<MemberDepositHoldItem> items) {
        memberCheckoutApi.holdDepositOnOrder(userId, items);
    }

    @Override
    public void releaseDepositOnAudit(Long userId, Long productId, int returnCount) {
        memberCheckoutApi.releaseDepositOnAudit(userId, productId, returnCount);
    }

    @Override
    public long countPendingDepositReturns() {
        return memberCheckoutApi.countPendingDepositReturns();
    }
}
