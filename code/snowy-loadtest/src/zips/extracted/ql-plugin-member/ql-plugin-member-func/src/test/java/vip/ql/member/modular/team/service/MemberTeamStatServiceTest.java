package vip.ql.member.modular.team.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.team.entity.UserTeamStat;
import vip.ql.member.modular.team.mapper.UserTeamStatMapper;
import vip.ql.member.modular.team.service.impl.MemberTeamStatServiceImpl;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberTeamStatServiceTest {

    private static final Long USER_A = 10L;
    private static final Long USER_B = 20L;
    private static final Long USER_C = 30L;

    private UserTeamStatMapper statMapper;
    private MemberReferrerChainHelper chainHelper;
    private MemberTeamStatServiceImpl service;
    private Map<Long, UserTeamStat> stats;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                UserTeamStat.class);
        statMapper = mock(UserTeamStatMapper.class);
        chainHelper = mock(MemberReferrerChainHelper.class);
        service = new MemberTeamStatServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", statMapper);
        ReflectionTestUtils.setField(service, "chainHelper", chainHelper);

        stats = new HashMap<>();
        seedStat(USER_A, 100);
        seedStat(USER_B, 100);
        seedStat(USER_C, 100);

        when(statMapper.selectById(any())).thenAnswer(inv -> stats.get(inv.getArgument(0)));
        when(statMapper.insert(any(UserTeamStat.class))).thenAnswer(inv -> {
            UserTeamStat row = inv.getArgument(0);
            stats.put(row.getUserId(), row);
            return 1;
        });
        when(statMapper.applyTeamDelta(any(), anyInt(), any())).thenAnswer(inv -> {
            Long userId = inv.getArgument(0);
            int countDelta = inv.getArgument(1);
            BigDecimal amountDelta = inv.getArgument(2);
            UserTeamStat stat = stats.get(userId);
            if (stat == null) {
                return 0;
            }
            stat.setTeamCount(Math.max(0, nullToZero(stat.getTeamCount()) + countDelta));
            BigDecimal next = nullToZeroAmount(stat.getTeamAmount()).add(amountDelta);
            stat.setTeamAmount(next.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : next);
            stat.setStatVersion(nullToZeroLong(stat.getStatVersion()) + 1);
            return 1;
        });
        when(statMapper.bumpDirectCount(any(), anyInt())).thenAnswer(inv -> {
            Long userId = inv.getArgument(0);
            int delta = inv.getArgument(1);
            UserTeamStat stat = stats.get(userId);
            if (stat == null) {
                return 0;
            }
            stat.setDirectCount(Math.max(0, nullToZero(stat.getDirectCount()) + delta));
            stat.setStatVersion(nullToZeroLong(stat.getStatVersion()) + 1);
            return 1;
        });
    }

    @Test
    void applyRebindDelta_movesSubtreeCountAlongAncestorChains() {
        when(chainHelper.listAncestorsInclusiveParent(USER_A)).thenReturn(List.of(USER_B));
        when(chainHelper.listAncestorsInclusiveParent(USER_C)).thenReturn(List.of());

        service.applyRebindDelta(USER_A, USER_C, 10, BigDecimal.ZERO);

        assertEquals(89, stats.get(USER_A).getTeamCount());
        assertEquals(89, stats.get(USER_B).getTeamCount());
        assertEquals(111, stats.get(USER_C).getTeamCount());
        verify(statMapper).applyTeamDelta(eq(USER_A), eq(-11), eq(BigDecimal.ZERO));
        verify(statMapper).applyTeamDelta(eq(USER_B), eq(-11), eq(BigDecimal.ZERO));
        verify(statMapper).applyTeamDelta(eq(USER_C), eq(11), eq(BigDecimal.ZERO));
    }

    @Test
    void bumpDirect_usesAtomicSql() {
        service.bumpDirect(USER_A, 2);
        assertEquals(2, stats.get(USER_A).getDirectCount());
        verify(statMapper).bumpDirectCount(USER_A, 2);
    }

    private void seedStat(Long userId, int teamCount) {
        UserTeamStat stat = new UserTeamStat();
        stat.setUserId(userId);
        stat.setTenantId("-1");
        stat.setDirectCount(0);
        stat.setTeamCount(teamCount);
        stat.setTeamAmount(BigDecimal.ZERO);
        stat.setStatVersion(0L);
        stats.put(userId, stat);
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
