/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service;

import vip.ql.member.modular.team.entity.UserTeamStat;

import java.math.BigDecimal;

/**
 * 用户团队统计：O(1) 读取与改绑祖先增量。
 */
public interface MemberTeamStatService {

    UserTeamStat getOrCreate(Long userId);

    void bumpDirect(Long userId, int delta);

    void applyRebindDelta(Long oldParentId, Long newParentId, int subtreeCountSnap,
                          BigDecimal subtreeAmountSnap);
}
