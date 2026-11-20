/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.team.entity.UserTeamRebindTask;
import vip.ql.member.modular.team.entity.UserTeamStat;
import vip.ql.member.modular.team.enums.MemberClosureStatusEnum;
import vip.ql.member.modular.team.enums.MemberRebindTaskStatusEnum;
import vip.ql.member.modular.team.mapper.UserTeamRebindTaskMapper;
import vip.ql.member.modular.team.result.MemberRebindResult;
import vip.ql.member.modular.team.result.RootDepth;
import vip.ql.member.modular.team.service.MemberReferrerChainHelper;
import vip.ql.member.modular.team.service.MemberTeamRebindService;
import vip.ql.member.modular.team.service.MemberTeamStatService;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.ten.core.context.TenContextHolder;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 同步改绑编排实现。
 */
@Service
public class MemberTeamRebindServiceImpl implements MemberTeamRebindService {

    private static final String DEFAULT_TENANT = "-1";
    private static final int DEFAULT_BATCH_SIZE = 1000;
    private static final int DEFAULT_MAX_RETRY = 5;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberReferrerMapper referrerMapper;

    @Resource
    private MemberReferrerChainHelper chainHelper;

    @Resource
    private MemberTeamStatService teamStatService;

    @Resource
    private UserTeamRebindTaskMapper taskMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public MemberRebindResult rebind(Long userId, Long newParentUserId) {
        if (userId == null || newParentUserId == null) {
            throw new CommonException("用户或推荐人不能为空");
        }
        if (userId.equals(newParentUserId)) {
            throw new CommonException("不能绑定自己为推荐人");
        }
        if (ObjectUtil.isEmpty(memberClientUserMapper.selectById(userId))) {
            throw new CommonException("用户不存在，userId值为：{}", userId);
        }
        if (ObjectUtil.isEmpty(memberClientUserMapper.selectById(newParentUserId))) {
            throw new CommonException("推荐人不存在，parentUserId值为：{}", newParentUserId);
        }

        // 先锁再校验：稳定顺序加锁，避免并发改绑死锁
        Long firstId = userId.compareTo(newParentUserId) <= 0 ? userId : newParentUserId;
        Long secondId = userId.equals(firstId) ? newParentUserId : userId;
        MemberReferrer firstLocked = selectForUpdate(firstId);
        MemberReferrer secondLocked = selectForUpdate(secondId);
        MemberReferrer referrer = userId.equals(firstId) ? firstLocked : secondLocked;
        MemberReferrer parentLocked = newParentUserId.equals(firstId) ? firstLocked : secondLocked;

        if (chainHelper.wouldCreateCycle(userId, newParentUserId)) {
            throw new CommonException("绑定推荐人会形成循环关系");
        }

        if (referrer != null && newParentUserId.equals(referrer.getParentUserId())) {
            return toResult(referrer);
        }

        Long oldParentUserId = referrer == null ? null : referrer.getParentUserId();
        boolean firstBind = oldParentUserId == null;

        UserTeamStat snapStat = teamStatService.getOrCreate(userId);
        int subtreeCountSnap = firstBind ? 0 : nullToZero(snapStat == null ? null : snapStat.getTeamCount());
        BigDecimal subtreeAmountSnap = firstBind ? BigDecimal.ZERO
                : nullToZeroAmount(snapStat == null ? null : snapStat.getTeamAmount());

        if (parentLocked == null) {
            parentLocked = ensureParentRow(newParentUserId);
        }

        RootDepth rootDepth = chainHelper.resolveRootDepth(newParentUserId);
        Long newRoot = rootDepth.getRootUserId() != null ? rootDepth.getRootUserId() : newParentUserId;
        int newDepth = rootDepth.getDepth() + 1;

        int parentLevel = ObjectUtil.isNotEmpty(parentLocked) && ObjectUtil.isNotEmpty(parentLocked.getLevel())
                ? parentLocked.getLevel() : 1;

        boolean insertReferrer = false;
        if (referrer == null) {
            referrer = new MemberReferrer();
            referrer.setUserId(userId);
            referrer.setStatus("ENABLE");
            referrer.setRelationVersion(0L);
            insertReferrer = true;
        }
        long newVersion = nullToZeroLong(referrer.getRelationVersion()) + 1;
        referrer.setParentUserId(newParentUserId);
        referrer.setRootUserId(newRoot);
        referrer.setDepth(newDepth);
        referrer.setRelationVersion(newVersion);
        referrer.setClosureStatus(MemberClosureStatusEnum.REBUILDING.getValue());
        referrer.setLevel(parentLevel + 1);
        if (insertReferrer) {
            stampTenant(referrer);
            referrerMapper.insert(referrer);
        } else {
            referrerMapper.updateById(referrer);
        }

        if (oldParentUserId != null) {
            teamStatService.bumpDirect(oldParentUserId, -1);
        }
        teamStatService.bumpDirect(newParentUserId, 1);

        Date now = new Date();
        UserTeamRebindTask task = new UserTeamRebindTask();
        task.setId(IdWorker.getId());
        task.setTenantId(DEFAULT_TENANT);
        task.setUserId(userId);
        task.setOldParentUserId(oldParentUserId);
        task.setNewParentUserId(newParentUserId);
        task.setTargetVersion(newVersion);
        task.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        task.setSubtreeCountSnap(subtreeCountSnap);
        task.setSubtreeAmountSnap(subtreeAmountSnap);
        task.setCursorDescendantId(0L);
        task.setStatApplied(0);
        task.setBatchSize(DEFAULT_BATCH_SIZE);
        task.setRetryCount(0);
        task.setMaxRetry(DEFAULT_MAX_RETRY);
        task.setCreateTime(now);
        task.setUpdateTime(now);
        taskMapper.insert(task);

        UserTeamRebindTask cancelPatch = new UserTeamRebindTask();
        cancelPatch.setStatus(MemberRebindTaskStatusEnum.CANCELLED.getValue());
        cancelPatch.setUpdateTime(now);
        taskMapper.update(cancelPatch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getUserId, userId)
                .in(UserTeamRebindTask::getStatus,
                        MemberRebindTaskStatusEnum.PENDING.getValue(),
                        MemberRebindTaskStatusEnum.FAILED.getValue())
                .lt(UserTeamRebindTask::getTargetVersion, newVersion));

        return toResult(referrer);
    }

    private void stampTenant(MemberReferrer row) {
        row.setTenantId(StrUtil.blankToDefault(TenContextHolder.get(), DEFAULT_TENANT));
    }

    private MemberReferrer selectForUpdate(Long userId) {
        return referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId)
                .last("FOR UPDATE"));
    }

    private MemberReferrer ensureParentRow(Long parentUserId) {
        MemberReferrer parentReferrer = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, parentUserId)
                .last("LIMIT 1"));
        if (ObjectUtil.isNotEmpty(parentReferrer)) {
            return parentReferrer;
        }
        MemberReferrer created = new MemberReferrer();
        created.setUserId(parentUserId);
        created.setStatus("ENABLE");
        created.setLevel(1);
        created.setRootUserId(parentUserId);
        created.setDepth(0);
        created.setRelationVersion(0L);
        created.setClosureStatus(MemberClosureStatusEnum.READY.getValue());
        stampTenant(created);
        referrerMapper.insert(created);
        return created;
    }

    private static MemberRebindResult toResult(MemberReferrer referrer) {
        MemberRebindResult result = new MemberRebindResult();
        result.setUserId(referrer.getUserId());
        result.setParentUserId(referrer.getParentUserId());
        result.setClosureStatus(referrer.getClosureStatus());
        result.setRelationVersion(referrer.getRelationVersion());
        return result;
    }

    private static int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static long nullToZeroLong(Long value) {
        return value == null ? 0L : value;
    }

    private static BigDecimal nullToZeroAmount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
