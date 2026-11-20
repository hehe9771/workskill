/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.blacklist.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.blacklist.entity.MemberUserBlacklist;
import vip.ql.member.modular.blacklist.param.*;

import java.io.Serializable;
import java.util.List;

/**
 * 会员用户黑名单服务
 *
 * @author lyq
 */
public interface MemberUserBlacklistService extends IService<MemberUserBlacklist> {

    Page<MemberUserBlacklist> page(MemberUserBlacklistPageParam pageParam);

    void add(MemberUserBlacklistAddParam addParam);

    void edit(MemberUserBlacklistEditParam editParam);

    void delete(List<MemberUserBlacklistIdParam> idParamList);

    MemberUserBlacklist detail(MemberUserBlacklistIdParam idParam);

    MemberUserBlacklist queryEntity(Serializable id);

    boolean canPay(Long userId);

    boolean canPointsExchange(Long userId);

    boolean canWithdraw(Long userId);

    boolean canTransfer(Long userId);

    boolean isDisabled(Long userId);

    void assertCanPay(Long userId);

    void assertCanWithdraw(Long userId);

    void assertCanTransfer(Long userId);

    /**
     * 冻结提现。已有黑名单则只关提现；无记录则新增且保持可支付。独立事务提交。
     */
    void freezeWithdraw(Long userId, String reason);

}
