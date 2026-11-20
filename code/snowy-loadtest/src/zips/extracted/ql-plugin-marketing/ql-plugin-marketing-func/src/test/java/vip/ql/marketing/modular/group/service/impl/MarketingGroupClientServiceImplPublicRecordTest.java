package vip.ql.marketing.modular.group.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.modular.group.entity.MarketingGroupActivity;
import vip.ql.marketing.modular.group.entity.MarketingGroupParticipant;
import vip.ql.marketing.modular.group.entity.MarketingGroupRecord;
import vip.ql.marketing.modular.group.mapper.MarketingGroupParticipantMapper;
import vip.ql.marketing.modular.group.mapper.MarketingGroupRecordMapper;
import vip.ql.marketing.modular.group.result.MarketingGroupParticipantClientResult;
import vip.ql.marketing.modular.group.result.MarketingGroupRecordClientResult;
import vip.ql.marketing.modular.group.service.MarketingGroupActivityService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingGroupClientServiceImplPublicRecordTest {

    private MarketingGroupActivityService activityService;
    private MarketingGroupRecordMapper recordMapper;
    private MarketingGroupParticipantMapper participantMapper;
    private MarketingGroupClientServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MarketingGroupRecord.class);
        activityService = mock(MarketingGroupActivityService.class);
        recordMapper = mock(MarketingGroupRecordMapper.class);
        participantMapper = mock(MarketingGroupParticipantMapper.class);
        service = new MarketingGroupClientServiceImpl();
        ReflectionTestUtils.setField(service, "marketingGroupActivityService", activityService);
        ReflectionTestUtils.setField(service, "marketingGroupRecordMapper", recordMapper);
        ReflectionTestUtils.setField(service, "marketingGroupParticipantMapper", participantMapper);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void recordDetailReturnsOnlyPublicParticipantFields() {
        MarketingGroupRecord record = groupingRecord();
        MarketingGroupParticipant participant = new MarketingGroupParticipant();
        participant.setUserId(1001L);
        participant.setUserName("公开昵称");
        participant.setUserPhone("13800000000");
        participant.setUserAvatar("https://example.test/avatar.png");
        participant.setOrderId(7001L);
        participant.setPayAmount(new BigDecimal("99.00"));
        participant.setPayTime(new Date());
        participant.setIsLeader("YES");

        when(recordMapper.selectById(501L)).thenReturn(record);
        when(activityService.queryEntity(401L)).thenReturn(publishedActivity());
        when(participantMapper.selectList(any())).thenReturn(java.util.List.of(participant));

        MarketingGroupRecordClientResult result = service.recordDetail(501L);

        assertEquals(501L, result.getId());
        assertEquals("公**", result.getParticipantList().get(0).getUserName());
        assertEquals("YES", result.getParticipantList().get(0).getIsLeader());
        assertPublicResultTypesExcludeSensitiveFields();
    }

    @Test
    void recordDetailRejectsEndedRecordBeforeLoadingParticipants() {
        MarketingGroupRecord record = groupingRecord();
        record.setEndTime(new Date(System.currentTimeMillis() - 1_000));
        when(recordMapper.selectById(501L)).thenReturn(record);

        assertThrows(CommonException.class, () -> service.recordDetail(501L));

        verify(activityService, never()).queryEntity(any());
        verify(participantMapper, never()).selectList(any());
    }

    @Test
    void recordDetailRejectsRecordFromUnpublishedActivity() {
        MarketingGroupActivity activity = publishedActivity();
        activity.setListingStatus("OFF");
        when(recordMapper.selectById(501L)).thenReturn(groupingRecord());
        when(activityService.queryEntity(401L)).thenReturn(activity);

        assertThrows(CommonException.class, () -> service.recordDetail(501L));

        verify(participantMapper, never()).selectList(any());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void openRecordPageUsesActiveRecordPredicatesAndPublicResult() {
        Page<MarketingGroupRecord> records = new Page<>(1, 20, 1);
        MarketingGroupRecord record = groupingRecord();
        record.setLeaderUserId(1001L);
        record.setPayAmount(new BigDecimal("88.00"));
        records.setRecords(java.util.List.of(record));
        when(activityService.queryEntity(401L)).thenReturn(publishedActivity());
        when(recordMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(records);

        Page<MarketingGroupRecordClientResult> result = service.openRecordPage(401L);

        ArgumentCaptor<Wrapper<MarketingGroupRecord>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(recordMapper).selectPage(any(Page.class), wrapperCaptor.capture());
        String sql = wrapperCaptor.getValue().getSqlSegment().toLowerCase();
        assertTrue(sql.contains("activity_id"));
        assertTrue(sql.contains("status"));
        assertTrue(sql.contains("start_time"));
        assertTrue(sql.contains("end_time"));
        assertEquals(501L, result.getRecords().get(0).getId());
        assertPublicResultTypesExcludeSensitiveFields();
    }

    private static void assertPublicResultTypesExcludeSensitiveFields() {
        Set<String> recordFields = Arrays.stream(MarketingGroupRecordClientResult.class.getDeclaredFields())
                .map(java.lang.reflect.Field::getName)
                .collect(Collectors.toSet());
        Set<String> participantFields = Arrays.stream(MarketingGroupParticipantClientResult.class.getDeclaredFields())
                .map(java.lang.reflect.Field::getName)
                .collect(Collectors.toSet());

        assertFalse(recordFields.contains("leaderUserId"));
        assertFalse(recordFields.contains("payAmount"));
        assertFalse(participantFields.contains("userId"));
        assertFalse(participantFields.contains("userPhone"));
        assertFalse(participantFields.contains("orderId"));
        assertFalse(participantFields.contains("payAmount"));
        assertFalse(participantFields.contains("payTime"));
    }

    private static MarketingGroupRecord groupingRecord() {
        MarketingGroupRecord record = new MarketingGroupRecord();
        record.setId(501L);
        record.setActivityId(401L);
        record.setLeaderUserName("团长");
        record.setLeaderUserAvatar("https://example.test/leader.png");
        record.setGroupSize(3);
        record.setCurrentSize(1);
        record.setStartTime(new Date(System.currentTimeMillis() - 60_000));
        record.setEndTime(new Date(System.currentTimeMillis() + 60_000));
        record.setStatus("GROUPING");
        return record;
    }

    private static MarketingGroupActivity publishedActivity() {
        MarketingGroupActivity activity = new MarketingGroupActivity();
        activity.setId(401L);
        activity.setListingStatus("ON");
        activity.setActivityStartTime(new Date(System.currentTimeMillis() - 60_000));
        activity.setActivityEndTime(new Date(System.currentTimeMillis() + 60_000));
        return activity;
    }
}
