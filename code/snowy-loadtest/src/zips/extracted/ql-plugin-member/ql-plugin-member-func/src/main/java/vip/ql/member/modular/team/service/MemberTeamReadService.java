/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service;

import vip.ql.member.modular.team.param.MemberTeamMembersParam;
import vip.ql.member.modular.team.result.MemberTeamMemberItemResult;
import vip.ql.member.modular.team.result.MemberTeamStatResult;

import java.util.List;

/**
 * 团队只读：O(1) 统计 + 闭包 keyset 成员列表。
 */
public interface MemberTeamReadService {

    MemberTeamStatResult teamStat(Long userId);

    List<MemberTeamMemberItemResult> teamMembers(MemberTeamMembersParam param);
}
