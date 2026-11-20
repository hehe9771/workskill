/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api;

import vip.ql.member.api.param.MemberDepositHoldItem;
import vip.ql.member.api.result.MemberAddressSnapshot;
import vip.ql.member.api.result.MemberCartSnapshot;

import java.util.List;

public interface MemberCheckoutApi {
    MemberAddressSnapshot getAddress(Long addressId);
    List<MemberAddressSnapshot> listAddresses(Long userId);
    MemberCartSnapshot getCart(Long cartId);
    void deleteCart(Long cartId);
    void assertCanPay(Long userId);
    void freezeWithdraw(Long userId, String reason);
    void assertCanWithdraw(Long userId);
    boolean canPointsExchange(Long userId);
    void holdDepositOnOrder(Long userId, List<MemberDepositHoldItem> items);
    void releaseDepositOnAudit(Long userId, Long productId, int returnCount);
    long countPendingDepositReturns();
}
