/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service;

import vip.ql.member.modular.team.result.MemberRebindResult;

/**
 * 同步改绑编排：邻接立刻更新 + 投递异步闭包重建任务。
 */
public interface MemberTeamRebindService {

    /**
     * 改绑推荐人（含首次绑定）。请求内短事务：锁行、校验、更新邻接、直推修正、落 PENDING 任务。
     */
    MemberRebindResult rebind(Long userId, Long newParentUserId);
}
