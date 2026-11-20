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
import vip.ql.member.modular.team.mapper.UserTeamClosureMapper;
import vip.ql.member.modular.team.mapper.UserTeamStatMapper;
import vip.ql.member.modular.team.service.MemberTeamClosureService;
import vip.ql.member.modular.team.service.MemberTeamStatService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberTeamClosureBackfillJobTest {

    private static final Long USER_A = 10L;
    private static final Long USER_B = 20L;

    private MemberReferrerMapper referrerMapper;
    private MemberTeamClosureService closureService;
    private UserTeamClosureMapper closureMapper;
    private MemberTeamStatService teamStatService;
    private UserTeamStatMapper statMapper;
    private MemberTeamClosureBackfillJob job;
    private Map<Long, UserTeamStat> stats;

    @BeforeEach
    void setUp() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), MemberReferrer.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), UserTeamClosure.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), UserTeamStat.class);

        referrerMapper = mock(MemberReferrerMapper.class);
        closureService = mock(MemberTeamClosureService.class);
        closureMapper = mock(UserTeamClosureMapper.class);
        teamStatService = mock(MemberTeamStatService.class);
        statMapper = mock(UserTeamStatMapper.class);
        job = new MemberTeamClosureBackfillJob();

        ReflectionTestUtils.setField(job, "referrerMapper", referrerMapper);
        ReflectionTestUtils.setField(job, "closureService", closureService);
        ReflectionTestUtils.setField(job, "closureMapper", closureMapper);
        ReflectionTestUtils.setField(job, "teamStatService", teamStatService);
        ReflectionTestUtils.setField(job, "statMapper", statMapper);
        ReflectionTestUtils.setField(job, "batchSize", 100);

        stats = new HashMap<>();
        UserTeamStat statA = new UserTeamStat();
        statA.setUserId(USER_A);
        statA.setDirectCount(0);
        statA.setTeamCount(0);
        statA.setTeamAmount(BigDecimal.ZERO);
        statA.setStatVersion(0L);
        stats.put(USER_A, statA);

        when(teamStatService.getOrCreate(USER_A)).thenAnswer(inv -> stats.get(USER_A));
        when(statMapper.updateById(any(UserTeamStat.class))).thenAnswer(inv -> {
            UserTeamStat row = inv.getArgument(0);
            stats.put(row.getUserId(), row);
            return 1;
        });
        when(referrerMapper.selectCount(any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            LambdaQueryWrapper<?> wrapper = inv.getArgument(0);
            String sql = wrapper.getSqlSegment();
            if (sql != null && sql.contains("parent_user_id")) {
                return 2L;
            }
            return 0L;
        });
        when(closureMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);
    }

    @Test
    void backfillClosureBatch_rebuildsEachUser() {
        MemberReferrer userA = member(USER_A);
        MemberReferrer userB = member(USER_B);
        when(referrerMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(userA, userB))
                .thenReturn(List.of());

        int processed = job.backfillClosureBatch();

        assertEquals(2, processed);
        verify(closureService).rebuildMemberAncestors(USER_A);
        verify(closureService).rebuildMemberAncestors(USER_B);
    }

    @Test
    void refreshUserStats_setsCountsWithoutTouchingTeamAmount() {
        assertTrue(job.refreshUserStats(USER_A));

        UserTeamStat updated = stats.get(USER_A);
        assertEquals(2, updated.getDirectCount());
        assertEquals(5, updated.getTeamCount());
        assertEquals(BigDecimal.ZERO, updated.getTeamAmount());
        assertEquals(1L, updated.getStatVersion());
    }

    private static MemberReferrer member(Long userId) {
        MemberReferrer referrer = new MemberReferrer();
        referrer.setUserId(userId);
        return referrer;
    }
}
