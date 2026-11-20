/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.team.entity.UserTeamClosure;
import vip.ql.member.modular.team.entity.UserTeamRebindTask;
import vip.ql.member.modular.team.enums.MemberClosureStatusEnum;
import vip.ql.member.modular.team.enums.MemberRebindTaskStatusEnum;
import vip.ql.member.modular.team.mapper.UserTeamClosureMapper;
import vip.ql.member.modular.team.mapper.UserTeamRebindTaskMapper;
import vip.ql.member.modular.team.result.RootDepth;
import vip.ql.member.modular.team.service.MemberReferrerChainHelper;
import vip.ql.member.modular.team.service.MemberTeamClosureService;
import vip.ql.member.modular.team.service.MemberTeamStatService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 用户团队闭包 Service 实现。
 */
@Service
public class MemberTeamClosureServiceImpl implements MemberTeamClosureService {

    private static final String DEFAULT_TENANT = "-1";

    @Resource
    private UserTeamClosureMapper closureMapper;

    @Resource
    private MemberReferrerChainHelper chainHelper;

    @Resource
    private UserTeamRebindTaskMapper taskMapper;

    @Resource
    private MemberReferrerMapper referrerMapper;

    @Resource
    private MemberTeamStatService teamStatService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void rebuildMemberAncestors(Long memberId) {
        if (memberId == null) {
            return;
        }
        closureMapper.delete(new LambdaQueryWrapper<UserTeamClosure>()
                .eq(UserTeamClosure::getDescendantId, memberId));

        List<Long> ancestors = chainHelper.listAncestorsInclusiveParent(memberId);
        int depth = 1;
        for (Long ancestorId : ancestors) {
            UserTeamClosure edge = new UserTeamClosure();
            edge.setAncestorId(ancestorId);
            edge.setDescendantId(memberId);
            edge.setDepth(depth++);
            edge.setTenantId(DEFAULT_TENANT);
            closureMapper.insert(edge);
        }

        Long rootUserId;
        int memberDepth;
        if (ancestors.isEmpty()) {
            rootUserId = memberId;
            memberDepth = 0;
        } else {
            Long parentId = ancestors.get(0);
            RootDepth rootDepth = chainHelper.resolveRootDepth(parentId);
            rootUserId = rootDepth.getRootUserId() != null ? rootDepth.getRootUserId() : parentId;
            memberDepth = rootDepth.getDepth() + 1;
        }
        MemberReferrer rootDepthPatch = new MemberReferrer();
        rootDepthPatch.setRootUserId(rootUserId);
        rootDepthPatch.setDepth(memberDepth);
        referrerMapper.update(rootDepthPatch, new LambdaUpdateWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, memberId));
    }

    @Override
    public List<Long> pageDescendantIds(Long ancestorId, Long afterId, int limit) {
        List<UserTeamClosure> rows = pageDescendantEdges(ancestorId, afterId, limit);
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = new ArrayList<>(rows.size());
        for (UserTeamClosure row : rows) {
            ids.add(row.getDescendantId());
        }
        return ids;
    }

    @Override
    public List<UserTeamClosure> pageDescendantEdges(Long ancestorId, Long afterId, int limit) {
        if (ancestorId == null || limit <= 0) {
            return Collections.emptyList();
        }
        long after = afterId == null ? 0L : afterId;
        List<UserTeamClosure> rows = closureMapper.selectList(new LambdaQueryWrapper<UserTeamClosure>()
                .eq(UserTeamClosure::getAncestorId, ancestorId)
                .gt(UserTeamClosure::getDescendantId, after)
                .orderByAsc(UserTeamClosure::getDescendantId)
                .last("LIMIT " + limit));
        return rows == null ? Collections.emptyList() : rows;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void finishRebindSuccess(UserTeamRebindTask task, MemberReferrer referrer) {
        Date now = new Date();

        MemberReferrer fresh = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, task.getUserId())
                .last("LIMIT 1"));
        Long currentVersion = fresh == null ? null : fresh.getRelationVersion();
        if (!Objects.equals(task.getTargetVersion(), currentVersion)) {
            UserTeamRebindTask cancelPatch = new UserTeamRebindTask();
            cancelPatch.setStatus(MemberRebindTaskStatusEnum.CANCELLED.getValue());
            cancelPatch.setLockedBy(null);
            cancelPatch.setLockedTime(null);
            cancelPatch.setUpdateTime(now);
            cancelPatch.setFinishTime(now);
            taskMapper.update(cancelPatch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                    .eq(UserTeamRebindTask::getId, task.getId()));
            task.setStatus(MemberRebindTaskStatusEnum.CANCELLED.getValue());
            return;
        }

        UserTeamRebindTask statPatch = new UserTeamRebindTask();
        statPatch.setStatApplied(1);
        statPatch.setUpdateTime(now);
        int statClaimed = taskMapper.update(statPatch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getId, task.getId())
                .and(w -> w.eq(UserTeamRebindTask::getStatApplied, 0).or().isNull(UserTeamRebindTask::getStatApplied)));

        if (statClaimed == 1) {
            int snapCount = task.getSubtreeCountSnap() == null ? 0 : task.getSubtreeCountSnap();
            BigDecimal snapAmount = task.getSubtreeAmountSnap() == null
                    ? BigDecimal.ZERO : task.getSubtreeAmountSnap();
            teamStatService.applyRebindDelta(
                    task.getOldParentUserId(),
                    task.getNewParentUserId(),
                    snapCount,
                    snapAmount);
            task.setStatApplied(1);
        }

        UserTeamRebindTask patch = new UserTeamRebindTask();
        patch.setStatus(MemberRebindTaskStatusEnum.SUCCESS.getValue());
        patch.setLockedBy(null);
        patch.setLockedTime(null);
        patch.setUpdateTime(now);
        patch.setFinishTime(now);
        taskMapper.update(patch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getId, task.getId()));

        MemberReferrer readyPatch = new MemberReferrer();
        readyPatch.setClosureStatus(MemberClosureStatusEnum.READY.getValue());
        int readyUpdated = referrerMapper.update(readyPatch, new LambdaUpdateWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, task.getUserId())
                .eq(MemberReferrer::getRelationVersion, task.getTargetVersion()));
        if (readyUpdated > 0 && referrer != null) {
            referrer.setClosureStatus(MemberClosureStatusEnum.READY.getValue());
        }

        task.setStatus(MemberRebindTaskStatusEnum.SUCCESS.getValue());
    }
}
