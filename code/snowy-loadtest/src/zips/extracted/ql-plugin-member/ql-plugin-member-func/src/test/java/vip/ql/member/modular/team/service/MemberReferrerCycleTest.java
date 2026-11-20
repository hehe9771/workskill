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

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MemberReferrerCycleTest {

    private MemberReferrerMapper referrerMapper;
    private MemberReferrerChainHelper helper;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberReferrer.class);
        referrerMapper = mock(MemberReferrerMapper.class);
        helper = new MemberReferrerChainHelper();
        ReflectionTestUtils.setField(helper, "referrerMapper", referrerMapper);
    }

    @Test
    void selfBind_isCycle() {
        assertTrue(helper.wouldCreateCycle(1L, 1L));
    }

    @Test
    void bindDownlineAsParent_isCycle() {
        MemberReferrer row3 = new MemberReferrer();
        row3.setUserId(3L);
        row3.setParentUserId(2L);
        MemberReferrer row2 = new MemberReferrer();
        row2.setUserId(2L);
        row2.setParentUserId(1L);

        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(row3, row2);

        assertTrue(helper.wouldCreateCycle(1L, 3L));
    }

    @Test
    void bindUnrelated_ok() {
        MemberReferrer row5 = new MemberReferrer();
        row5.setUserId(5L);
        row5.setParentUserId(6L);
        MemberReferrer row6 = new MemberReferrer();
        row6.setUserId(6L);
        row6.setParentUserId(null);

        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(row5, row6);

        assertFalse(helper.wouldCreateCycle(1L, 5L));
    }

    @Test
    void depthExceeds64_treatedAsCycleOrError() {
        AtomicLong cursor = new AtomicLong(1000L);
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            long uid = cursor.get();
            MemberReferrer row = new MemberReferrer();
            row.setUserId(uid);
            row.setParentUserId(uid - 1);
            cursor.set(uid - 1);
            return row;
        });

        assertTrue(helper.wouldCreateCycle(1L, 1000L));
    }
}
