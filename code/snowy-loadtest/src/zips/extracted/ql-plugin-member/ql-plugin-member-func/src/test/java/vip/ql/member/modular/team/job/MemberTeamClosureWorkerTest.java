package vip.ql.member.modular.team.job;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.team.entity.UserTeamRebindTask;
import vip.ql.member.modular.team.enums.MemberClosureStatusEnum;
import vip.ql.member.modular.team.enums.MemberRebindTaskStatusEnum;
import vip.ql.member.modular.team.mapper.UserTeamClosureMapper;
import vip.ql.member.modular.team.mapper.UserTeamRebindTaskMapper;
import vip.ql.member.modular.team.service.MemberReferrerChainHelper;
import vip.ql.member.modular.team.service.MemberTeamClosureService;
import vip.ql.member.modular.team.service.MemberTeamStatService;
import vip.ql.member.modular.team.service.impl.MemberTeamClosureServiceImpl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberTeamClosureWorkerTest {

    private static final Long USER_U = 1L;
    private static final Long OLD_PARENT = 10L;
    private static final Long NEW_PARENT = 20L;
    private static final Long TASK_ID = 100L;

    private UserTeamRebindTaskMapper taskMapper;
    private MemberReferrerMapper referrerMapper;
    private MemberTeamClosureService closureService;
    private MemberTeamStatService teamStatService;
    private MemberTeamRebindWorker worker;

    private List<UserTeamRebindTask> tasks;
    private MemberReferrer referrer;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                UserTeamRebindTask.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberReferrer.class);

        taskMapper = mock(UserTeamRebindTaskMapper.class);
        referrerMapper = mock(MemberReferrerMapper.class);
        teamStatService = mock(MemberTeamStatService.class);

        MemberTeamClosureServiceImpl closureServiceImpl = spy(new MemberTeamClosureServiceImpl());
        ReflectionTestUtils.setField(closureServiceImpl, "closureMapper", mock(UserTeamClosureMapper.class));
        ReflectionTestUtils.setField(closureServiceImpl, "chainHelper", mock(MemberReferrerChainHelper.class));
        ReflectionTestUtils.setField(closureServiceImpl, "taskMapper", taskMapper);
        ReflectionTestUtils.setField(closureServiceImpl, "referrerMapper", referrerMapper);
        ReflectionTestUtils.setField(closureServiceImpl, "teamStatService", teamStatService);
        doNothing().when(closureServiceImpl).rebuildMemberAncestors(any());
        closureService = closureServiceImpl;

        worker = new MemberTeamRebindWorker();
        ReflectionTestUtils.setField(worker, "taskMapper", taskMapper);
        ReflectionTestUtils.setField(worker, "referrerMapper", referrerMapper);
        ReflectionTestUtils.setField(worker, "closureService", closureService);
        ReflectionTestUtils.setField(worker, "lockTimeoutMs", 300_000L);

        tasks = new ArrayList<>();
        referrer = new MemberReferrer();
        referrer.setId(501L);
        referrer.setUserId(USER_U);
        referrer.setParentUserId(NEW_PARENT);
        referrer.setRelationVersion(6L);
        referrer.setClosureStatus(MemberClosureStatusEnum.REBUILDING.getValue());

        when(taskMapper.selectOne(any(LambdaQueryWrapper.class))).thenAnswer(inv -> tasks.stream()
                .filter(t -> MemberRebindTaskStatusEnum.PENDING.getValue().equals(t.getStatus()))
                .findFirst()
                .orElse(null));
        when(taskMapper.update(any(UserTeamRebindTask.class), any(Wrapper.class))).thenAnswer(inv -> {
            UserTeamRebindTask patch = inv.getArgument(0);
            UserTeamRebindTask target = tasks.isEmpty() ? null : tasks.get(0);
            if (target == null) {
                return 0;
            }
            if (patch.getStatApplied() != null && patch.getStatApplied() == 1 && patch.getStatus() == null) {
                if (target.getStatApplied() != null && target.getStatApplied() != 0) {
                    return 0;
                }
                target.setStatApplied(1);
                target.setUpdateTime(patch.getUpdateTime() != null ? patch.getUpdateTime() : new Date());
                return 1;
            }
            if (patch.getStatus() != null) {
                target.setStatus(patch.getStatus());
            }
            if (patch.getCursorDescendantId() != null) {
                target.setCursorDescendantId(patch.getCursorDescendantId());
            }
            if (patch.getStatApplied() != null) {
                target.setStatApplied(patch.getStatApplied());
            }
            if (patch.getRetryCount() != null) {
                target.setRetryCount(patch.getRetryCount());
            }
            if (patch.getErrorMsg() != null) {
                target.setErrorMsg(patch.getErrorMsg());
            }
            if (patch.getLockedBy() != null || patch.getStatus() != null) {
                target.setLockedBy(patch.getLockedBy());
                target.setLockedTime(patch.getLockedTime());
            }
            if (patch.getFinishTime() != null) {
                target.setFinishTime(patch.getFinishTime());
            }
            target.setUpdateTime(patch.getUpdateTime() != null ? patch.getUpdateTime() : new Date());
            return 1;
        });
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(referrer);
        when(referrerMapper.update(any(MemberReferrer.class), any(Wrapper.class))).thenAnswer(inv -> {
            MemberReferrer patch = inv.getArgument(0);
            if (patch.getClosureStatus() != null) {
                referrer.setClosureStatus(patch.getClosureStatus());
            }
            if (patch.getRootUserId() != null) {
                referrer.setRootUserId(patch.getRootUserId());
            }
            if (patch.getDepth() != null) {
                referrer.setDepth(patch.getDepth());
            }
            return 1;
        });
        when(referrerMapper.updateById(any(MemberReferrer.class))).thenAnswer(inv -> {
            MemberReferrer patch = inv.getArgument(0);
            if (patch.getClosureStatus() != null) {
                referrer.setClosureStatus(patch.getClosureStatus());
            }
            return 1;
        });
    }

    @Test
    void versionMismatchCancelsTask() {
        UserTeamRebindTask task = seedPendingTask(5L, 0L, 0);
        referrer.setRelationVersion(6L);

        worker.pollAndRun();

        assertEquals(MemberRebindTaskStatusEnum.CANCELLED.getValue(), task.getStatus());
        verify(closureService, never()).rebuildMemberAncestors(any());
        verify(teamStatService, never()).applyRebindDelta(any(), any(), anyInt(), any());
    }

    @Test
    void versionMismatchAtFinishCancelsWithoutDeltaOrReady() {
        UserTeamRebindTask task = seedPendingTask(6L, 0L, 0);
        AtomicInteger selects = new AtomicInteger();
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            if (selects.getAndIncrement() == 0) {
                return referrer;
            }
            MemberReferrer newer = new MemberReferrer();
            newer.setId(referrer.getId());
            newer.setUserId(USER_U);
            newer.setRelationVersion(7L);
            newer.setClosureStatus(MemberClosureStatusEnum.REBUILDING.getValue());
            return newer;
        });
        when(closureService.pageDescendantIds(eq(USER_U), eq(0L), eq(2)))
                .thenReturn(Collections.emptyList());

        worker.pollAndRun();

        assertEquals(MemberRebindTaskStatusEnum.CANCELLED.getValue(), task.getStatus());
        verify(teamStatService, never()).applyRebindDelta(any(), any(), anyInt(), any());
        assertEquals(MemberClosureStatusEnum.REBUILDING.getValue(), referrer.getClosureStatus());
        assertEquals(0, task.getStatApplied());
    }

    @Test
    void advancesCursorAndLeavesPendingWhenBatchHasMore() {
        UserTeamRebindTask task = seedPendingTask(6L, 0L, 0);
        when(closureService.pageDescendantIds(eq(USER_U), eq(0L), eq(2)))
                .thenReturn(List.of(101L, 102L));

        worker.pollAndRun();

        verify(closureService).rebuildMemberAncestors(USER_U);
        verify(closureService).rebuildMemberAncestors(101L);
        verify(closureService).rebuildMemberAncestors(102L);
        assertEquals(102L, task.getCursorDescendantId());
        assertEquals(MemberRebindTaskStatusEnum.PENDING.getValue(), task.getStatus());
        verify(teamStatService, never()).applyRebindDelta(any(), any(), anyInt(), any());
        assertEquals(MemberClosureStatusEnum.REBUILDING.getValue(), referrer.getClosureStatus());
    }

    @Test
    void statAppliedOnlyOnceOnSuccess() {
        UserTeamRebindTask task = seedPendingTask(6L, 0L, 0);
        when(closureService.pageDescendantIds(eq(USER_U), eq(0L), eq(2)))
                .thenReturn(Collections.emptyList());

        worker.pollAndRun();

        verify(teamStatService, times(1)).applyRebindDelta(
                eq(OLD_PARENT), eq(NEW_PARENT), eq(7), eq(new BigDecimal("12.50")));
        assertEquals(1, task.getStatApplied());
        assertEquals(MemberRebindTaskStatusEnum.SUCCESS.getValue(), task.getStatus());
        assertEquals(MemberClosureStatusEnum.READY.getValue(), referrer.getClosureStatus());

        task.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        when(closureService.pageDescendantIds(eq(USER_U), eq(0L), eq(2)))
                .thenReturn(Collections.emptyList());

        worker.pollAndRun();

        verify(teamStatService, times(1)).applyRebindDelta(any(), any(), anyInt(), any());
        assertEquals(1, task.getStatApplied());
        assertEquals(MemberRebindTaskStatusEnum.SUCCESS.getValue(), task.getStatus());
    }

    @Test
    void exceptionRetriesThenFails() {
        UserTeamRebindTask task = seedPendingTask(6L, 0L, 0);
        task.setRetryCount(0);
        task.setMaxRetry(2);
        doThrow(new RuntimeException("boom")).when(closureService).rebuildMemberAncestors(USER_U);

        worker.pollAndRun();

        assertEquals(MemberRebindTaskStatusEnum.PENDING.getValue(), task.getStatus());
        assertEquals(1, task.getRetryCount());
        assertNull(task.getLockedBy());
        assertEquals("boom", task.getErrorMsg());

        task.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        worker.pollAndRun();

        assertEquals(MemberRebindTaskStatusEnum.FAILED.getValue(), task.getStatus());
        assertEquals(2, task.getRetryCount());
        assertNull(task.getLockedBy());
    }

    private UserTeamRebindTask seedPendingTask(long targetVersion, long cursor, int statApplied) {
        UserTeamRebindTask task = new UserTeamRebindTask();
        task.setId(TASK_ID);
        task.setUserId(USER_U);
        task.setOldParentUserId(OLD_PARENT);
        task.setNewParentUserId(NEW_PARENT);
        task.setTargetVersion(targetVersion);
        task.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        task.setSubtreeCountSnap(7);
        task.setSubtreeAmountSnap(new BigDecimal("12.50"));
        task.setCursorDescendantId(cursor);
        task.setStatApplied(statApplied);
        task.setBatchSize(2);
        task.setRetryCount(0);
        task.setMaxRetry(5);
        task.setCreateTime(new Date());
        tasks.add(task);
        return task;
    }
}
