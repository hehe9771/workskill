/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service;

import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.team.entity.UserTeamClosure;
import vip.ql.member.modular.team.entity.UserTeamRebindTask;

import java.util.List;

/**
 * 用户团队闭包：按当前邻接重建祖先边、按祖先 keyset 分页后代。
 */
public interface MemberTeamClosureService {

    /**
     * 删除 descendant=memberId 的全部边，沿当前 parent 链重插 (ancestor, memberId, depth)，depth 从 1 起。
     */
    void rebuildMemberAncestors(Long memberId);

    /**
     * 按 ancestor 做 keyset 分页：descendant_id &gt; afterId，按 descendant_id 升序，最多 limit 条。
     */
    List<Long> pageDescendantIds(Long ancestorId, Long afterId, int limit);

    /**
     * 同 {@link #pageDescendantIds}，附带 depth（闭包边）。
     */
    List<UserTeamClosure> pageDescendantEdges(Long ancestorId, Long afterId, int limit);

    /**
     * 闭包重建完成：CAS 认领 stat_applied 后幂等 applyRebindDelta，同事务置 task SUCCESS 与 referrer READY。
     */
    void finishRebindSuccess(UserTeamRebindTask task, MemberReferrer referrer);
}
