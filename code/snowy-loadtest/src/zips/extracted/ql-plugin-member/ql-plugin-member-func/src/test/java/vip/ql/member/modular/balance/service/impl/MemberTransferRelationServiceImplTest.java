package vip.ql.member.modular.balance.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.balance.enums.MemberBalanceTransferRelationEnum;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MemberTransferRelationServiceImplTest {

    private MemberReferrerMapper referrerMapper;
    private MemberTransferRelationServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberReferrer.class);
        referrerMapper = mock(MemberReferrerMapper.class);
        service = new MemberTransferRelationServiceImpl();
        ReflectionTestUtils.setField(service, "memberReferrerMapper", referrerMapper);
    }

    @Test
    void downlineWithinDepthAllowed() {
        // walk from 3: parent 2, then parent 1
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(row(3L, 2L), row(2L, 1L));
        assertEquals(MemberBalanceTransferRelationEnum.DOWNLINE.getValue(),
                service.resolveAllowedRelation(1L, 3L));
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(row(3L, 2L), row(2L, 1L));
        assertTrue(service.isDownlineOf(1L, 3L));
    }

    @Test
    void uplineWithinDepthAllowed() {
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(row(3L, 2L), row(2L, 1L));
        assertEquals(MemberBalanceTransferRelationEnum.UPLINE.getValue(),
                service.resolveAllowedRelation(3L, 1L));
    }

    @Test
    void depthExceedsMaxReturnsFalseAndRejects() {
        // isAncestor walks at most 64 hops; infinite chain never hits ancestor 0
        AtomicLong cursor = new AtomicLong(1000L);
        when(referrerMapper.selectOne(any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            long uid = cursor.getAndDecrement();
            return row(uid, uid - 1);
        });
        assertFalse(service.isDownlineOf(0L, 1000L));

        cursor.set(1000L);
        assertThrows(CommonException.class, () -> service.resolveAllowedRelation(0L, 1000L));
    }

    private static MemberReferrer row(Long userId, Long parentUserId) {
        MemberReferrer row = new MemberReferrer();
        row.setUserId(userId);
        row.setParentUserId(parentUserId);
        return row;
    }
}
