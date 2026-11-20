/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.param.MemberBalanceAsyncTransferParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;
import vip.ql.member.modular.balance.result.MemberBalanceLookupResult;
import vip.ql.member.modular.balance.result.MemberUserBalanceSummaryResult;

/**
 * 会员余额异步转账服务
 *
 * @author lyq
 */
public interface MemberBalanceAsyncTransferService {

    /** 返回指定角色可用余额（转出额度） */
    MemberUserBalanceSummaryResult summary(Long userId, String roleId);

    MemberBalanceLookupResult lookup(Long fromUserId, Long toUserId);

    MemberBalanceTransfer submit(Long fromUserId, MemberBalanceAsyncTransferParam param);

    /** 后台会员钱包异步转账：扣转出会员余额，单据 PENDING，入账走 processOne */
    MemberBalanceTransfer submitMemberWallet(MemberBalanceTransferParam param);

    Page<MemberBalanceTransfer> page(Long userId, MemberBalanceTransferPageParam pageParam);

    MemberBalanceTransfer detail(Long userId, String id);

    /** 调度扫单入账 */
    void processPendingBatch(int limit);

    /**
     * 处理单笔 PENDING 入账（调度与 MQ 消费者共用，幂等）
     */
    void processOne(String transferId);
}
