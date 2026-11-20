/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service;

import org.springframework.stereotype.Service;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;
import vip.ql.member.modular.balance.result.MemberBalanceGiftConfigResult;
import vip.ql.member.modular.blacklist.service.MemberUserBlacklistService;

/**
 * 会员C端余额礼服务
 *
 * @author lyq
 */
@Service
public class MemberClientBalanceGiftService {

    private final MemberClientGiftGuard memberClientGiftGuard;
    private final MemberTransferRelationService memberTransferRelationService;
    private final MemberBalanceAsyncTransferService memberBalanceAsyncTransferService;
    private final MemberUserBlacklistService memberUserBlacklistService;

    public MemberClientBalanceGiftService(MemberClientGiftGuard memberClientGiftGuard,
                                          MemberTransferRelationService memberTransferRelationService,
                                          MemberBalanceAsyncTransferService memberBalanceAsyncTransferService,
                                          MemberUserBlacklistService memberUserBlacklistService) {
        this.memberClientGiftGuard = memberClientGiftGuard;
        this.memberTransferRelationService = memberTransferRelationService;
        this.memberBalanceAsyncTransferService = memberBalanceAsyncTransferService;
        this.memberUserBlacklistService = memberUserBlacklistService;
    }

    public MemberBalanceGiftConfigResult giftConfig() {
        return memberClientGiftGuard.giftConfig();
    }

    public MemberBalanceTransfer submitPersonal(Long fromUserId, MemberBalanceTransferParam transferParam) {
        memberUserBlacklistService.assertCanTransfer(fromUserId);
        memberClientGiftGuard.assertAllowed(fromUserId, null);
        memberTransferRelationService.resolveAllowedRelation(fromUserId, transferParam.getToUserId());
        transferParam.setFromUserId(fromUserId);
        return memberBalanceAsyncTransferService.submitMemberWallet(transferParam);
    }
}
