/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.param.MemberDepositHoldItem;
import vip.ql.member.api.result.MemberAddressSnapshot;
import vip.ql.member.api.result.MemberCartSnapshot;
import vip.ql.member.modular.address.entity.MemberUserAddress;
import vip.ql.member.modular.address.service.MemberUserAddressService;
import vip.ql.member.modular.blacklist.service.MemberUserBlacklistService;
import vip.ql.member.modular.cart.entity.MemberUserCart;
import vip.ql.member.modular.cart.service.MemberUserCartService;
import vip.ql.member.modular.deposit.entity.MemberDepositReturn;
import vip.ql.member.modular.deposit.service.MemberDepositBucketService;
import vip.ql.member.modular.deposit.service.MemberDepositReturnService;

import java.util.ArrayList;
import java.util.List;

/**
 * 会员结算 API 实现。地址/购物车/黑名单委托现有服务；押金占用委托事务方法 holdOnOrder，不查商品表。
 *
 * @author lyq
 */
@Component("memberCheckoutApiProvider")
public class MemberCheckoutApiProvider implements MemberCheckoutApi {

    private static final String AUDIT_PENDING = "10";

    @Resource
    private MemberUserAddressService memberUserAddressService;
    @Resource
    private MemberUserCartService memberUserCartService;
    @Resource
    private MemberUserBlacklistService memberUserBlacklistService;
    @Resource
    private MemberDepositBucketService memberDepositBucketService;
    @Resource
    private MemberDepositReturnService memberDepositReturnService;

    @Override
    public MemberAddressSnapshot getAddress(Long addressId) {
        MemberUserAddress entity = memberUserAddressService.queryEntity(addressId);
        if (entity == null) {
            return null;
        }
        MemberAddressSnapshot snapshot = new MemberAddressSnapshot();
        BeanUtil.copyProperties(entity, snapshot);
        return snapshot;
    }

    @Override
    public List<MemberAddressSnapshot> listAddresses(Long userId) {
        if (userId == null) {
            return List.of();
        }
        List<MemberUserAddress> rows = memberUserAddressService.clientList(userId);
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<MemberAddressSnapshot> result = new ArrayList<>();
        for (MemberUserAddress entity : rows) {
            if (entity == null) {
                continue;
            }
            MemberAddressSnapshot snapshot = new MemberAddressSnapshot();
            BeanUtil.copyProperties(entity, snapshot);
            result.add(snapshot);
        }
        return result;
    }

    @Override
    public MemberCartSnapshot getCart(Long cartId) {
        MemberUserCart entity = memberUserCartService.queryEntity(cartId);
        if (entity == null) {
            return null;
        }
        MemberCartSnapshot snapshot = new MemberCartSnapshot();
        BeanUtil.copyProperties(entity, snapshot);
        return snapshot;
    }

    @Override
    public void deleteCart(Long cartId) {
        memberUserCartService.removeById(cartId);
    }

    @Override
    public void assertCanPay(Long userId) {
        memberUserBlacklistService.assertCanPay(userId);
    }

    @Override
    public void freezeWithdraw(Long userId, String reason) {
        memberUserBlacklistService.freezeWithdraw(userId, reason);
    }

    @Override
    public void assertCanWithdraw(Long userId) {
        memberUserBlacklistService.assertCanWithdraw(userId);
    }

    @Override
    public boolean canPointsExchange(Long userId) {
        return memberUserBlacklistService.canPointsExchange(userId);
    }

    @Override
    public void holdDepositOnOrder(Long userId, List<MemberDepositHoldItem> items) {
        memberDepositBucketService.holdOnOrder(userId, items);
    }

    @Override
    public void releaseDepositOnAudit(Long userId, Long productId, int returnCount) {
        memberDepositBucketService.releaseOnAudit(userId, productId, returnCount);
    }

    @Override
    public long countPendingDepositReturns() {
        return memberDepositReturnService.count(new LambdaQueryWrapper<MemberDepositReturn>()
                .eq(MemberDepositReturn::getAuditStatus, AUDIT_PENDING));
    }
}
