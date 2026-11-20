/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.member.api.param.MemberDepositHoldItem;
import vip.ql.member.api.result.MemberAddressSnapshot;
import vip.ql.member.api.result.MemberCartSnapshot;

import java.util.List;

@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberCheckoutFeign", primary = false)
public interface MemberCheckoutFeign {

    @PostMapping("/feign/member/checkout/getAddress")
    MemberAddressSnapshot getAddress(@RequestParam("addressId") Long addressId);

    @PostMapping("/feign/member/checkout/listAddresses")
    List<MemberAddressSnapshot> listAddresses(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/checkout/getCart")
    MemberCartSnapshot getCart(@RequestParam("cartId") Long cartId);

    @PostMapping("/feign/member/checkout/deleteCart")
    void deleteCart(@RequestParam("cartId") Long cartId);

    @PostMapping("/feign/member/checkout/assertCanPay")
    void assertCanPay(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/checkout/freezeWithdraw")
    void freezeWithdraw(@RequestParam("userId") Long userId, @RequestParam("reason") String reason);

    @PostMapping("/feign/member/checkout/assertCanWithdraw")
    void assertCanWithdraw(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/checkout/canPointsExchange")
    boolean canPointsExchange(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/checkout/holdDepositOnOrder")
    void holdDepositOnOrder(@RequestParam("userId") Long userId, @RequestBody List<MemberDepositHoldItem> items);

    @PostMapping("/feign/member/checkout/releaseDepositOnAudit")
    void releaseDepositOnAudit(@RequestParam("userId") Long userId, @RequestParam("productId") Long productId,
                               @RequestParam("returnCount") int returnCount);

    @PostMapping("/feign/member/checkout/countPendingDepositReturns")
    long countPendingDepositReturns();
}
