/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.team.entity.UserTeamRebindTask;
import vip.ql.member.modular.team.enums.MemberRebindTaskStatusEnum;
import vip.ql.member.modular.team.mapper.UserTeamRebindTaskMapper;
import vip.ql.member.modular.team.service.MemberTeamClosureService;
import java.net.InetAddress;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 改绑闭包重建 Worker：领取 PENDING 任务，分批重建闭包，幂等应用人数/业绩增量。
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ql.member.team.rebind-worker-enabled", havingValue = "true", matchIfMissing = true)
public class MemberTeamRebindWorker {

    private static final int DEFAULT_BATCH_SIZE = 1000;
    private static final int DEFAULT_MAX_RETRY = 5;
    private static final int ERROR_MSG_MAX = 500;

    @Resource
    private UserTeamRebindTaskMapper taskMapper;

    @Resource
    private MemberReferrerMapper referrerMapper;

    @Resource
    private MemberTeamClosureService closureService;

    @Value("${ql.member.team.rebind-lock-timeout-ms:300000}")
    private long lockTimeoutMs;

    private final String workerId = resolveWorkerId();

    @Scheduled(fixedDelayString = "${ql.member.team.rebind-fixed-delay-ms:5000}")
    public void poll() {
        try {
            pollAndRun();
        } catch (Exception e) {
            log.error("member team rebind worker failed", e);
        }
    }

    /**
     * 找回超时 RUNNING、领取一条 PENDING 并推进一批（或收尾 SUCCESS）。
     */
    public void pollAndRun() {
        reclaimTimedOut();
        UserTeamRebindTask task = claimPending();
        if (task == null) {
            return;
        }
        processClaimed(task);
    }

    void reclaimTimedOut() {
        Date cutoff = new Date(System.currentTimeMillis() - lockTimeoutMs);
        UserTeamRebindTask patch = new UserTeamRebindTask();
        patch.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        patch.setLockedBy(null);
        patch.setLockedTime(null);
        patch.setUpdateTime(new Date());
        taskMapper.update(patch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getStatus, MemberRebindTaskStatusEnum.RUNNING.getValue())
                .lt(UserTeamRebindTask::getLockedTime, cutoff));
    }

    UserTeamRebindTask claimPending() {
        UserTeamRebindTask pending = taskMapper.selectOne(new LambdaQueryWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getStatus, MemberRebindTaskStatusEnum.PENDING.getValue())
                .orderByAsc(UserTeamRebindTask::getCreateTime)
                .last("LIMIT 1"));
        if (pending == null) {
            return null;
        }
        Date now = new Date();
        UserTeamRebindTask patch = new UserTeamRebindTask();
        patch.setStatus(MemberRebindTaskStatusEnum.RUNNING.getValue());
        patch.setLockedBy(workerId);
        patch.setLockedTime(now);
        patch.setUpdateTime(now);
        int updated = taskMapper.update(patch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getId, pending.getId())
                .eq(UserTeamRebindTask::getStatus, MemberRebindTaskStatusEnum.PENDING.getValue()));
        if (updated == 0) {
            return null;
        }
        pending.setStatus(MemberRebindTaskStatusEnum.RUNNING.getValue());
        pending.setLockedBy(workerId);
        pending.setLockedTime(now);
        pending.setUpdateTime(now);
        return pending;
    }

    void processClaimed(UserTeamRebindTask task) {
        try {
            doProcessClaimed(task);
        } catch (Exception e) {
            log.error("member team rebind task failed, taskId={}", task.getId(), e);
            markFailedOrRetry(task, e);
        }
    }

    private void doProcessClaimed(UserTeamRebindTask task) {
        MemberReferrer referrer = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, task.getUserId())
                .last("LIMIT 1"));
        Long currentVersion = referrer == null ? null : referrer.getRelationVersion();
        if (!Objects.equals(task.getTargetVersion(), currentVersion)) {
            markCancelled(task);
            return;
        }

        Long userId = task.getUserId();
        long cursor = task.getCursorDescendantId() == null ? 0L : task.getCursorDescendantId();
        if (cursor <= 0L) {
            closureService.rebuildMemberAncestors(userId);
        }

        int batchSize = task.getBatchSize() == null || task.getBatchSize() <= 0
                ? DEFAULT_BATCH_SIZE : task.getBatchSize();
        List<Long> descendantIds = closureService.pageDescendantIds(userId, cursor, batchSize);
        if (descendantIds != null && !descendantIds.isEmpty()) {
            for (Long memberId : descendantIds) {
                closureService.rebuildMemberAncestors(memberId);
            }
            long nextCursor = descendantIds.get(descendantIds.size() - 1);
            markPendingWithCursor(task, nextCursor);
            return;
        }

        closureService.finishRebindSuccess(task, referrer);
    }

    private void markCancelled(UserTeamRebindTask task) {
        Date now = new Date();
        UserTeamRebindTask patch = new UserTeamRebindTask();
        patch.setStatus(MemberRebindTaskStatusEnum.CANCELLED.getValue());
        patch.setLockedBy(null);
        patch.setLockedTime(null);
        patch.setUpdateTime(now);
        patch.setFinishTime(now);
        taskMapper.update(patch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getId, task.getId()));
        task.setStatus(MemberRebindTaskStatusEnum.CANCELLED.getValue());
    }

    private void markPendingWithCursor(UserTeamRebindTask task, long nextCursor) {
        Date now = new Date();
        UserTeamRebindTask patch = new UserTeamRebindTask();
        patch.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        patch.setCursorDescendantId(nextCursor);
        patch.setLockedBy(null);
        patch.setLockedTime(null);
        patch.setUpdateTime(now);
        taskMapper.update(patch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getId, task.getId()));
        task.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        task.setCursorDescendantId(nextCursor);
    }

    private void markFailedOrRetry(UserTeamRebindTask task, Exception e) {
        Date now = new Date();
        int retry = (task.getRetryCount() == null ? 0 : task.getRetryCount()) + 1;
        int maxRetry = task.getMaxRetry() == null || task.getMaxRetry() <= 0
                ? DEFAULT_MAX_RETRY : task.getMaxRetry();
        String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        if (msg.length() > ERROR_MSG_MAX) {
            msg = msg.substring(0, ERROR_MSG_MAX);
        }

        UserTeamRebindTask patch = new UserTeamRebindTask();
        patch.setRetryCount(retry);
        patch.setErrorMsg(msg);
        patch.setLockedBy(null);
        patch.setLockedTime(null);
        patch.setUpdateTime(now);
        if (retry >= maxRetry) {
            patch.setStatus(MemberRebindTaskStatusEnum.FAILED.getValue());
            patch.setFinishTime(now);
        } else {
            patch.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        }
        taskMapper.update(patch, new LambdaUpdateWrapper<UserTeamRebindTask>()
                .eq(UserTeamRebindTask::getId, task.getId()));
        task.setRetryCount(retry);
        task.setErrorMsg(msg);
        task.setStatus(patch.getStatus());
        task.setLockedBy(null);
        task.setLockedTime(null);
    }

    private static String resolveWorkerId() {
        try {
            return InetAddress.getLocalHost().getHostName() + "-" + UUID.randomUUID().toString().substring(0, 8);
        } catch (Exception e) {
            return "rebind-" + UUID.randomUUID().toString().substring(0, 8);
        }
    }
}
