/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.team.entity.UserTeamClosure;
import vip.ql.member.modular.team.entity.UserTeamStat;
import vip.ql.member.modular.team.enums.MemberClosureStatusEnum;
import vip.ql.member.modular.team.param.MemberTeamMembersParam;
import vip.ql.member.modular.team.result.MemberTeamMemberItemResult;
import vip.ql.member.modular.team.result.MemberTeamStatResult;
import vip.ql.member.modular.team.service.MemberTeamClosureService;
import vip.ql.member.modular.team.service.MemberTeamReadService;
import vip.ql.member.modular.team.service.MemberTeamStatService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 团队只读 Service 实现。
 */
@Service
public class MemberTeamReadServiceImpl implements MemberTeamReadService {

    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 200;

    @Resource
    private MemberTeamStatService teamStatService;

    @Resource
    private MemberTeamClosureService closureService;

    @Resource
    private MemberReferrerMapper referrerMapper;

    @Override
    public MemberTeamStatResult teamStat(Long userId) {
        if (userId == null) {
            throw new CommonException("userId不能为空");
        }
        UserTeamStat stat = teamStatService.getOrCreate(userId);
        MemberTeamStatResult result = new MemberTeamStatResult();
        result.setUserId(userId);
        result.setDirectCount(stat == null || stat.getDirectCount() == null ? 0 : stat.getDirectCount());
        result.setTeamCount(stat == null || stat.getTeamCount() == null ? 0 : stat.getTeamCount());
        result.setTeamAmount(stat == null || stat.getTeamAmount() == null ? BigDecimal.ZERO : stat.getTeamAmount());
        result.setClosureStatus(resolveClosureStatus(userId));
        return result;
    }

    @Override
    public List<MemberTeamMemberItemResult> teamMembers(MemberTeamMembersParam param) {
        if (param == null || param.getUserId() == null) {
            throw new CommonException("userId不能为空");
        }
        int limit = normalizeLimit(param.getLimit());
        List<UserTeamClosure> edges = closureService.pageDescendantEdges(
                param.getUserId(), param.getAfterId(), limit);
        if (edges.isEmpty()) {
            return Collections.emptyList();
        }
        List<MemberTeamMemberItemResult> items = new ArrayList<>(edges.size());
        for (UserTeamClosure edge : edges) {
            MemberTeamMemberItemResult item = new MemberTeamMemberItemResult();
            item.setUserId(edge.getDescendantId());
            item.setDepth(edge.getDepth());
            items.add(item);
        }
        return items;
    }

    private String resolveClosureStatus(Long userId) {
        MemberReferrer row = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId)
                .last("LIMIT 1"));
        if (row == null || row.getClosureStatus() == null || row.getClosureStatus().isBlank()) {
            return MemberClosureStatusEnum.READY.getValue();
        }
        return row.getClosureStatus();
    }

    private static int normalizeLimit(Integer limit) {
        if (limit == null || limit < 1) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, MAX_LIMIT);
    }
}
