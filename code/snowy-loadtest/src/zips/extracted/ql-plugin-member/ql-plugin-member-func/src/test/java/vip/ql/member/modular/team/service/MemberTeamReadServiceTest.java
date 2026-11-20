package vip.ql.member.modular.team.service;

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
import vip.ql.member.modular.team.param.MemberTeamMembersParam;
import vip.ql.member.modular.team.result.MemberTeamMemberItemResult;
import vip.ql.member.modular.team.result.MemberTeamStatResult;
import vip.ql.member.modular.team.service.impl.MemberTeamReadServiceImpl;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MemberTeamReadServiceTest {

    private static final Long USER = 100L;

    private MemberTeamStatService teamStatService;
    private MemberTeamClosureService closureService;
    private MemberReferrerMapper referrerMapper;
    private MemberTeamReadServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberReferrer.class);
        teamStatService = mock(MemberTeamStatService.class);
        closureService = mock(MemberTeamClosureService.class);
        referrerMapper = mock(MemberReferrerMapper.class);
        service = new MemberTeamReadServiceImpl();
        ReflectionTestUtils.setField(service, "teamStatService", teamStatService);
        ReflectionTestUtils.setField(service, "closureService", closureService);
        ReflectionTestUtils.setField(service, "referrerMapper", referrerMapper);
    }

    @Test
    void teamStat_readsO1CountsAndClosureStatus() {
        UserTeamStat stat = new UserTeamStat();
        stat.setUserId(USER);
        stat.setDirectCount(3);
        stat.setTeamCount(42);
        stat.setTeamAmount(new BigDecimal("99.50"));
        when(teamStatService.getOrCreate(USER)).thenReturn(stat);

        MemberReferrer ref = new MemberReferrer();
        ref.setUserId(USER);
        ref.setClosureStatus(MemberClosureStatusEnum.REBUILDING.getValue());
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(ref);

        MemberTeamStatResult result = service.teamStat(USER);
        assertEquals(USER, result.getUserId());
        assertEquals(3, result.getDirectCount());
        assertEquals(42, result.getTeamCount());
        assertEquals(new BigDecimal("99.50"), result.getTeamAmount());
        assertEquals(MemberClosureStatusEnum.REBUILDING.getValue(), result.getClosureStatus());
    }

    @Test
    void teamMembers_keysetReturnsIdAndDepth() {
        UserTeamClosure e1 = edge(USER, 201L, 1);
        UserTeamClosure e2 = edge(USER, 202L, 2);
        when(closureService.pageDescendantEdges(eq(USER), eq(0L), eq(50)))
                .thenReturn(List.of(e1, e2));

        MemberTeamMembersParam param = new MemberTeamMembersParam();
        param.setUserId(USER);
        param.setAfterId(0L);
        param.setLimit(50);

        List<MemberTeamMemberItemResult> items = service.teamMembers(param);
        assertEquals(2, items.size());
        assertEquals(201L, items.get(0).getUserId());
        assertEquals(1, items.get(0).getDepth());
        assertEquals(202L, items.get(1).getUserId());
        assertEquals(2, items.get(1).getDepth());
    }

    private static UserTeamClosure edge(Long ancestor, Long descendant, int depth) {
        UserTeamClosure edge = new UserTeamClosure();
        edge.setAncestorId(ancestor);
        edge.setDescendantId(descendant);
        edge.setDepth(depth);
        return edge;
    }
}
