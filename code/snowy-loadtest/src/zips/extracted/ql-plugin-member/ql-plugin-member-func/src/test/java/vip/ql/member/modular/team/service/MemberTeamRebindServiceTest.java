package vip.ql.member.modular.team.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;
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
import vip.ql.member.modular.team.service.impl.MemberTeamRebindServiceImpl;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.ten.core.context.TenContextHolder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberTeamRebindServiceTest {

    private static final Long USER_U = 1L;
    private static final Long OLD_PARENT = 10L;
    private static final Long NEW_PARENT = 20L;
    private static final Long DOWNLINE = 3L;

    private MemberClientUserMapper clientUserMapper;
    private MemberReferrerMapper referrerMapper;
    private MemberReferrerChainHelper chainHelper;
    private MemberTeamStatService teamStatService;
    private UserTeamRebindTaskMapper taskMapper;
    private MemberTeamRebindServiceImpl service;

    private Map<Long, MemberReferrer> referrers;
    private List<UserTeamRebindTask> tasks;

    @AfterEach
    void clearTenant() {
        TenContextHolder.remove();
    }

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberReferrer.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                UserTeamRebindTask.class);

        clientUserMapper = mock(MemberClientUserMapper.class);
        referrerMapper = mock(MemberReferrerMapper.class);
        chainHelper = mock(MemberReferrerChainHelper.class);
        teamStatService = mock(MemberTeamStatService.class);
        taskMapper = mock(UserTeamRebindTaskMapper.class);

        service = new MemberTeamRebindServiceImpl();
        ReflectionTestUtils.setField(service, "memberClientUserMapper", clientUserMapper);
        ReflectionTestUtils.setField(service, "referrerMapper", referrerMapper);
        ReflectionTestUtils.setField(service, "chainHelper", chainHelper);
        ReflectionTestUtils.setField(service, "teamStatService", teamStatService);
        ReflectionTestUtils.setField(service, "taskMapper", taskMapper);

        referrers = new HashMap<>();
        tasks = new ArrayList<>();

        when(clientUserMapper.selectById(any())).thenReturn(new MemberClientUser());
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            return referrers.get(USER_U);
        });
        when(referrerMapper.updateById(any(MemberReferrer.class))).thenAnswer(inv -> {
            MemberReferrer row = inv.getArgument(0);
            referrers.put(row.getUserId(), row);
            return 1;
        });
        when(referrerMapper.insert(any(MemberReferrer.class))).thenAnswer(inv -> {
            MemberReferrer row = inv.getArgument(0);
            if (row.getId() == null) {
                row.setId(900L);
            }
            referrers.put(row.getUserId(), row);
            return 1;
        });
        when(taskMapper.insert(any(UserTeamRebindTask.class))).thenAnswer(inv -> {
            UserTeamRebindTask task = inv.getArgument(0);
            tasks.add(task);
            return 1;
        });
    }

    @Test
    void rejectSelf() {
        CommonException ex = assertThrows(CommonException.class,
                () -> service.rebind(USER_U, USER_U));
        assertTrue(ex.getMessage().contains("不能绑定自己为推荐人"));
        verify(taskMapper, never()).insert(any());
    }

    @Test
    void rejectCycle_locksBeforeValidate() {
        seedReferrer(USER_U, OLD_PARENT, OLD_PARENT, 0);
        seedReferrer(DOWNLINE, USER_U, OLD_PARENT, 1);
        AtomicInteger selects = new AtomicInteger();
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            int n = selects.getAndIncrement();
            // lock order: min(1,3)=1 then 3
            if (n == 0) {
                return referrers.get(USER_U);
            }
            return referrers.get(DOWNLINE);
        });
        when(chainHelper.wouldCreateCycle(USER_U, DOWNLINE)).thenReturn(true);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.rebind(USER_U, DOWNLINE));
        assertTrue(ex.getMessage().contains("循环"));
        verify(taskMapper, never()).insert(any());

        InOrder order = inOrder(referrerMapper, chainHelper);
        order.verify(referrerMapper, times(2)).selectOne(any(LambdaQueryWrapper.class));
        order.verify(chainHelper).wouldCreateCycle(USER_U, DOWNLINE);
    }

    @Test
    void successCreatesPendingTaskAndSetsRebuilding() {
        seedReferrer(USER_U, OLD_PARENT, 5L, 0);
        MemberReferrer newParentRow = seedReferrer(NEW_PARENT, null, NEW_PARENT, 0);
        newParentRow.setRelationVersion(0L);

        AtomicInteger selectCalls = new AtomicInteger();
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            int n = selectCalls.getAndIncrement();
            // lock order: min(1,20)=1 then 20
            if (n == 0) {
                return referrers.get(USER_U);
            }
            return referrers.get(NEW_PARENT);
        });

        UserTeamStat snap = new UserTeamStat();
        snap.setUserId(USER_U);
        snap.setTeamCount(7);
        snap.setTeamAmount(new BigDecimal("12.50"));
        when(teamStatService.getOrCreate(USER_U)).thenReturn(snap);
        when(chainHelper.wouldCreateCycle(USER_U, NEW_PARENT)).thenReturn(false);
        when(chainHelper.resolveRootDepth(NEW_PARENT)).thenReturn(new RootDepth(NEW_PARENT, 0));

        UserTeamRebindTask olderPending = new UserTeamRebindTask();
        olderPending.setId(100L);
        olderPending.setUserId(USER_U);
        olderPending.setTargetVersion(5L);
        olderPending.setStatus(MemberRebindTaskStatusEnum.PENDING.getValue());
        tasks.add(olderPending);

        when(taskMapper.update(any(UserTeamRebindTask.class), any(Wrapper.class))).thenAnswer(inv -> {
            UserTeamRebindTask patch = inv.getArgument(0);
            for (UserTeamRebindTask t : tasks) {
                if (USER_U.equals(t.getUserId())
                        && (MemberRebindTaskStatusEnum.PENDING.getValue().equals(t.getStatus())
                        || MemberRebindTaskStatusEnum.FAILED.getValue().equals(t.getStatus()))
                        && t.getTargetVersion() != null
                        && t.getTargetVersion() < 6L) {
                    t.setStatus(patch.getStatus());
                }
            }
            return 1;
        });

        MemberRebindResult result = service.rebind(USER_U, NEW_PARENT);

        assertEquals(USER_U, result.getUserId());
        assertEquals(NEW_PARENT, result.getParentUserId());
        assertEquals(MemberClosureStatusEnum.REBUILDING.getValue(), result.getClosureStatus());
        assertEquals(6L, result.getRelationVersion());

        MemberReferrer updated = referrers.get(USER_U);
        assertEquals(NEW_PARENT, updated.getParentUserId());
        assertEquals(NEW_PARENT, updated.getRootUserId());
        assertEquals(1, updated.getDepth());
        assertEquals(6L, updated.getRelationVersion());
        assertEquals(MemberClosureStatusEnum.REBUILDING.getValue(), updated.getClosureStatus());

        verify(teamStatService).bumpDirect(OLD_PARENT, -1);
        verify(teamStatService).bumpDirect(NEW_PARENT, 1);
        verify(teamStatService, never()).applyRebindDelta(any(), any(), anyInt(), any());

        ArgumentCaptor<UserTeamRebindTask> taskCap = ArgumentCaptor.forClass(UserTeamRebindTask.class);
        verify(taskMapper).insert(taskCap.capture());
        UserTeamRebindTask inserted = taskCap.getValue();
        assertEquals(MemberRebindTaskStatusEnum.PENDING.getValue(), inserted.getStatus());
        assertEquals(USER_U, inserted.getUserId());
        assertEquals(OLD_PARENT, inserted.getOldParentUserId());
        assertEquals(NEW_PARENT, inserted.getNewParentUserId());
        assertEquals(6L, inserted.getTargetVersion());
        assertEquals(7, inserted.getSubtreeCountSnap());
        assertEquals(0, new BigDecimal("12.50").compareTo(inserted.getSubtreeAmountSnap()));
        assertEquals(0, inserted.getStatApplied());

        assertEquals(MemberRebindTaskStatusEnum.CANCELLED.getValue(), olderPending.getStatus());
    }

    @Test
    void firstBindWritesCurrentTenantOnInsertedReferrerRows() {
        TenContextHolder.put("tenant-a");
        when(chainHelper.wouldCreateCycle(USER_U, NEW_PARENT)).thenReturn(false);
        when(chainHelper.resolveRootDepth(NEW_PARENT)).thenReturn(new RootDepth(NEW_PARENT, 0));
        when(teamStatService.getOrCreate(USER_U)).thenReturn(new UserTeamStat());

        service.rebind(USER_U, NEW_PARENT);

        ArgumentCaptor<MemberReferrer> inserted = ArgumentCaptor.forClass(MemberReferrer.class);
        verify(referrerMapper, times(2)).insert(inserted.capture());
        assertEquals("tenant-a", inserted.getAllValues().get(0).getTenantId());
        assertEquals(NEW_PARENT, inserted.getAllValues().get(0).getUserId());
        assertEquals("tenant-a", inserted.getAllValues().get(1).getTenantId());
        assertEquals(USER_U, inserted.getAllValues().get(1).getUserId());
    }

    @Test
    void firstBindUsesDefaultTenantWhenContextEmpty() {
        TenContextHolder.remove();
        when(chainHelper.wouldCreateCycle(USER_U, NEW_PARENT)).thenReturn(false);
        when(chainHelper.resolveRootDepth(NEW_PARENT)).thenReturn(new RootDepth(NEW_PARENT, 0));
        when(teamStatService.getOrCreate(USER_U)).thenReturn(new UserTeamStat());

        service.rebind(USER_U, NEW_PARENT);

        ArgumentCaptor<MemberReferrer> inserted = ArgumentCaptor.forClass(MemberReferrer.class);
        verify(referrerMapper, times(2)).insert(inserted.capture());
        assertEquals("-1", inserted.getAllValues().get(0).getTenantId());
        assertEquals("-1", inserted.getAllValues().get(1).getTenantId());
    }

    private MemberReferrer seedReferrer(Long userId, Long parentUserId, Long rootUserId, int depth) {
        MemberReferrer row = new MemberReferrer();
        row.setId(userId);
        row.setUserId(userId);
        row.setParentUserId(parentUserId);
        row.setRootUserId(rootUserId);
        row.setDepth(depth);
        row.setRelationVersion(5L);
        row.setClosureStatus(MemberClosureStatusEnum.READY.getValue());
        row.setStatus("ENABLE");
        row.setLevel(1);
        referrers.put(userId, row);
        return row;
    }
}
