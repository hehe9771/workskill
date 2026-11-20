package vip.ql.member.modular.deposit.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.deposit.entity.MemberDepositBucket;
import vip.ql.member.modular.deposit.mapper.MemberDepositBucketMapper;
import vip.ql.member.modular.deposit.result.MemberDepositBucketClientResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberDepositClientBoundaryTest {

    private MemberDepositBucketMapper bucketMapper;
    private MemberDepositBucketServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberDepositBucket.class);
        bucketMapper = mock(MemberDepositBucketMapper.class);
        service = new MemberDepositBucketServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", bucketMapper);
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void bucketListQueryIsBoundToAuthenticatedUser() {
        MemberDepositBucket bucket = new MemberDepositBucket();
        bucket.setUserId(2060383997L);
        bucket.setProductId(753507805L);
        bucket.setBucketCount(2);
        when(bucketMapper.selectList(any(Wrapper.class))).thenReturn(List.of(bucket));

        List<MemberDepositBucket> result = service.listByUser(2060383997L);

        ArgumentCaptor<LambdaQueryWrapper<MemberDepositBucket>> captor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(bucketMapper).selectList(captor.capture());
        LambdaQueryWrapper<MemberDepositBucket> query = captor.getValue();
        String sql = query.getSqlSegment();
        assertTrue(sql.contains("user_id"));
        assertTrue(sql.contains("bucket_count"));
        assertTrue(query.getParamNameValuePairs().containsValue(2060383997L));
        assertEquals(1, result.size());
    }

    @Test
    void publicResultContainsOnlyReturnWorkflowFields() {
        MemberDepositBucket bucket = new MemberDepositBucket();
        bucket.setTenantId("tenant-secret");
        bucket.setUserId(1107768026L);
        bucket.setProductId(753507805L);
        bucket.setProductName("桶装水押金桶");
        bucket.setBucketCount(2);
        bucket.setStatus("NORMAL");

        MemberDepositBucketClientResult result = MemberDepositBucketClientResult.from(bucket);

        assertEquals(753507805L, result.getProductId());
        assertFalse(hasField(MemberDepositBucketClientResult.class, "id"));
        assertFalse(hasField(MemberDepositBucketClientResult.class, "userId"));
        assertFalse(hasField(MemberDepositBucketClientResult.class, "tenantId"));
        assertFalse(hasField(MemberDepositBucketClientResult.class, "createUser"));
    }

    private static boolean hasField(Class<?> type, String fieldName) {
        try {
            type.getDeclaredField(fieldName);
            return true;
        } catch (NoSuchFieldException ignored) {
            return false;
        }
    }
}
