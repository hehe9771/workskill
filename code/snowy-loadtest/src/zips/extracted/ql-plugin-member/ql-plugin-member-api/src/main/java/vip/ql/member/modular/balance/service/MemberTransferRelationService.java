/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service;

/**
 * 用户余额转账关系校验（下级整树 / 上级链）
 *
 * @author lyq
 */
public interface MemberTransferRelationService {

    /**
     * @return DOWNLINE / UPLINE，不允许则抛业务异常
     */
    String resolveAllowedRelation(Long fromUserId, Long toUserId);

    /**
     * ancestorUserId 是否为 descendantUserId 的上级（沿 agent_user.parent 向上）。
     * 同用户返回 true（视为自身网体）。
     */
    boolean isDownlineOf(Long ancestorUserId, Long descendantUserId);
}
