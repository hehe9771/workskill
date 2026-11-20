package vip.ql.member.modular.team.job;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.team.entity.UserTeamClosure;
import vip.ql.member.modular.team.entity.UserTeamStat;
import vip.ql.member.modular.team.enums.MemberClosureStatusEnum;
import vip.ql.member.modular.team.mapper.UserTeamClosureMapper;
import vip.ql.member.modular.team.mapper.UserTeamStatMapper;
import vip.ql.member.modular.team.service.MemberTeamStatService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MemberTeamStatReconcileJobTest {

    private static final Long USER_ID = 100L;

    private MemberReferrerMapper referrerMapper;
    private UserTeamClosureMapper closureMapper;
    private UserTeamStatMapper statMapper;
    private MemberTeamStatService teamStatService;
    private MemberTeamStatReconcileJob job;
    private Map<Long, UserTeamStat> stats;

    @BeforeEach
    void setUp() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), MemberReferrer.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), UserTeamClosure.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), UserTeamStat.class);

        referrerMapper = mock(MemberReferrerMapper.class);
        closureMapper = mock(UserTeamClosureMapper.class);
        statMapper = mock(UserTeamStatMapper.class);
        teamStatService = mock(MemberTeamStatService.class);
        job = new MemberTeamStatReconcileJob();

        ReflectionTestUtils.setField(job, "referrerMapper", referrerMapper);
        ReflectionTestUtils.setField(job, "closureMapper", closureMapper);
        ReflectionTestUtils.setField(job, "statMapper", statMapper);
        ReflectionTestUtils.setField(job, "teamStatService", teamStatService);
        ReflectionTestUtils.setField(job, "batchSize", 200);

        stats = new HashMap<>();
        UserTeamStat drifted = new UserTeamStat();
        drifted.setUserId(USER_ID);
        drifted.setDirectCount(5);
        drifted.setTeamCount(10);
        drifted.setStatVersion(3L);
        stats.put(USER_ID, drifted);

        when(teamStatService.getOrCreate(USER_ID)).thenAnswer(inv -> stats.get(USER_ID));
        when(statMapper.updateById(any(UserTeamStat.class))).thenAnswer(inv -> {
            UserTeamStat row = inv.getArgument(0);
            stats.put(row.getUserId(), row);
            return 1;
        });
        when(referrerMapper.selectCount(any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            LambdaQueryWrapper<?> wrapper = inv.getArgument(0);
            String sql = wrapper.getSqlSegment();
            if (sql != null && sql.contains("parent_user_id")) {
                return 3L;
            }
            return 0L;
        });
        when(closureMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(8L);
    }

    @Test
    void reconcileUser_fixesDriftToActualCounts() {
        assertTrue(job.reconcileUser(USER_ID));

        UserTeamStat fixed = stats.get(USER_ID);
        assertEquals(3, fixed.getDirectCount());
        assertEquals(8, fixed.getTeamCount());
        assertEquals(4L, fixed.getStatVersion());
    }

    @Test
    void reconcileUser_noOpWhenCountsMatch() {
        stats.get(USER_ID).setDirectCount(3);
        stats.get(USER_ID).setTeamCount(8);

        assertFalse(job.reconcileUser(USER_ID));
        assertEquals(3L, stats.get(USER_ID).getStatVersion());
    }

    @Test
    void reconcileBatch_onlyProcessesReadyUsers() {
        MemberReferrer ready = new MemberReferrer();
        ready.setUserId(USER_ID);
        ready.setClosureStatus(MemberClosureStatusEnum.READY.getValue());

        when(referrerMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(ready));

        int fixed = job.reconcileBatch();

        assertEquals(1, fixed);
        assertEquals(3, stats.get(USER_ID).getDirectCount());
        assertEquals(8, stats.get(USER_ID).getTeamCount());
    }
}
