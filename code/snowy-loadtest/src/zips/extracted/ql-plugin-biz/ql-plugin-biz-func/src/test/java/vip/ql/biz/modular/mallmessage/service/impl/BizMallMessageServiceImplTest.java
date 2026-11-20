/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessage;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessageTarget;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageMapper;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageReadMapper;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageTargetMapper;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageIdParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageSaveParam;
import vip.ql.common.exception.CommonException;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BizMallMessageServiceImplTest {

    @Mock
    private BizMallMessageMapper bizMallMessageMapper;
    @Mock
    private BizMallMessageTargetMapper bizMallMessageTargetMapper;
    @Mock
    private BizMallMessageReadMapper bizMallMessageReadMapper;
    @Mock
    private MemberProfileApi memberProfileApi;
    @Mock
    private MemberClientUserMapper memberClientUserMapper;

    @InjectMocks
    private BizMallMessageServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), BizMallMessage.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), BizMallMessageTarget.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), MemberClientUser.class);
        ReflectionTestUtils.setField(service, "baseMapper", bizMallMessageMapper);
    }

    @Test
    void systemDraftForcesAllUsersAndSkipsTargetRows() {
        when(bizMallMessageMapper.insert(any(BizMallMessage.class))).thenReturn(1);
        BizMallMessageSaveParam param = base();
        param.setMessageType("SYSTEM");
        param.setTargetType(10);
        param.setTargetIds(List.of("GOLD"));

        service.draft(param);

        ArgumentCaptor<BizMallMessage> captor = ArgumentCaptor.forClass(BizMallMessage.class);
        verify(bizMallMessageMapper).insert(captor.capture());
        assertEquals(0, captor.getValue().getTargetType());
        assertEquals(10, captor.getValue().getStatus());
        verify(bizMallMessageTargetMapper).physicalDeleteByMessageId(captor.getValue().getId());
        verify(bizMallMessageTargetMapper, never()).insert(any(BizMallMessageTarget.class));
    }

    @Test
    void draftReplacesTargetsWithPhysicalDelete() {
        when(bizMallMessageMapper.insert(any(BizMallMessage.class))).thenReturn(1);
        when(bizMallMessageTargetMapper.insert(any(BizMallMessageTarget.class))).thenReturn(1);
        BizMallMessageSaveParam param = base();
        param.setMessageType("BUSINESS");
        param.setTargetType(10);
        param.setTargetIds(List.of("GOLD", "GOLD", " SILVER "));

        service.draft(param);

        ArgumentCaptor<BizMallMessage> messageCaptor = ArgumentCaptor.forClass(BizMallMessage.class);
        verify(bizMallMessageMapper).insert(messageCaptor.capture());
        Long messageId = messageCaptor.getValue().getId();
        verify(bizMallMessageTargetMapper).physicalDeleteByMessageId(messageId);
        ArgumentCaptor<BizMallMessageTarget> targetCaptor = ArgumentCaptor.forClass(BizMallMessageTarget.class);
        verify(bizMallMessageTargetMapper, times(2)).insert(targetCaptor.capture());
        assertEquals(List.of("GOLD", "SILVER"), targetCaptor.getAllValues().stream().map(BizMallMessageTarget::getTargetValue).toList());
        assertTrue(targetCaptor.getAllValues().stream().allMatch(row -> messageId.equals(row.getMessageId())));
    }

    @Test
    void scheduledPublishKeepsFutureSendTime() {
        when(bizMallMessageMapper.insert(any(BizMallMessage.class))).thenReturn(1);
        when(memberClientUserMapper.selectCount(any())).thenReturn(8L);
        Date future = new Date(System.currentTimeMillis() + 86_400_000L);
        BizMallMessageSaveParam param = base();
        param.setMessageType("SYSTEM");
        param.setSendMode("SCHEDULED");
        param.setSendTime(future);

        service.publish(param);

        ArgumentCaptor<BizMallMessage> captor = ArgumentCaptor.forClass(BizMallMessage.class);
        verify(bizMallMessageMapper).insert(captor.capture());
        assertEquals(30, captor.getValue().getStatus());
        assertEquals(future, captor.getValue().getSendTime());
        assertTrue(captor.getValue().getSendTime().after(new Date()));
        verify(bizMallMessageTargetMapper).physicalDeleteByMessageId(captor.getValue().getId());
    }

    @Test
    void withdrawSetsWithdrawn() {
        BizMallMessage existing = new BizMallMessage();
        existing.setId(9L);
        existing.setStatus(30);
        when(bizMallMessageMapper.selectById(9L)).thenReturn(existing);
        when(bizMallMessageMapper.updateById(any(BizMallMessage.class))).thenReturn(1);
        BizMallMessageIdParam param = new BizMallMessageIdParam();
        param.setId(9L);

        service.withdraw(param);

        ArgumentCaptor<BizMallMessage> captor = ArgumentCaptor.forClass(BizMallMessage.class);
        verify(bizMallMessageMapper).updateById(captor.capture());
        assertEquals(50, captor.getValue().getStatus());
    }

    @Test
    void secondSaveImmediatePriorityOneClearsSendTimeAndDocParam() {
        BizMallMessage existing = new BizMallMessage();
        existing.setId(11L);
        existing.setStatus(10);
        existing.setSendTime(new Date(System.currentTimeMillis() + 86_400_000L));
        existing.setDocParam("{\"type\":2,\"popupCycle\":3}");
        when(bizMallMessageMapper.selectById(11L)).thenReturn(existing);
        when(bizMallMessageMapper.updateById(any(BizMallMessage.class))).thenReturn(1);
        when(bizMallMessageMapper.update(isNull(), any())).thenReturn(1);

        BizMallMessageSaveParam param = base();
        param.setId(11L);
        param.setSendMode("IMMEDIATE");
        param.setPriority(1);
        param.setSendTime(new Date(System.currentTimeMillis() + 86_400_000L));
        param.setHomePushDisplayType(2);
        param.setHomePushMode(3);

        service.draft(param);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaUpdateWrapper<BizMallMessage>> captor = ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
        verify(bizMallMessageMapper).update(isNull(), captor.capture());
        String sqlSet = captor.getValue().getSqlSet();
        assertTrue(sqlSet.contains("send_time"));
        assertTrue(sqlSet.contains("doc_param"));
        assertEquals(2, captor.getValue().getParamNameValuePairs().values().stream().filter(value -> value == null).count());
        assertNull(existing.getSendTime());
        assertNull(existing.getDocParam());
    }

    @Test
    void expireDueMarksPastPublishedOnly() {
        Date now = new Date(1_700_000_000_000L);
        Date pastExpire = new Date(now.getTime() - 60_000L);

        BizMallMessage expired = new BizMallMessage();
        expired.setId(1L);
        expired.setStatus(30);
        expired.setExpireTime(pastExpire);

        when(bizMallMessageMapper.selectList(any())).thenReturn(List.of(expired));
        when(bizMallMessageMapper.updateById(any(BizMallMessage.class))).thenReturn(1);

        int count = service.expireDue(now);

        assertEquals(1, count);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaQueryWrapper<BizMallMessage>> queryCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(bizMallMessageMapper).selectList(queryCaptor.capture());
        LambdaQueryWrapper<BizMallMessage> query = queryCaptor.getValue();
        String querySql = query.getSqlSegment();
        String querySqlUpper = querySql.toUpperCase();
        assertTrue(querySql.contains("status"), () -> "expected status filter in: " + querySql);
        assertTrue(query.getParamNameValuePairs().containsValue(30),
                () -> "expected published status 30 in: " + query.getParamNameValuePairs());
        assertTrue(querySqlUpper.contains("EXPIRE_TIME") && querySqlUpper.contains("IS NOT NULL"),
                () -> "expected expire_time IS NOT NULL in: " + querySql);
        assertTrue(querySqlUpper.contains("EXPIRE_TIME") && querySqlUpper.contains("<="),
                () -> "expected expire_time <= in: " + querySql);

        ArgumentCaptor<BizMallMessage> captor = ArgumentCaptor.forClass(BizMallMessage.class);
        verify(bizMallMessageMapper, times(1)).updateById(captor.capture());
        assertEquals(60, captor.getValue().getStatus());
        assertEquals(1L, captor.getValue().getId());
    }

    @Test
    void publishedCannotEdit() {
        BizMallMessage existing = new BizMallMessage();
        existing.setId(9L);
        existing.setStatus(30);
        when(bizMallMessageMapper.selectById(9L)).thenReturn(existing);
        BizMallMessageSaveParam param = base();
        param.setId(9L);

        CommonException ex = assertThrows(CommonException.class, () -> service.draft(param));
        assertEquals("已发布的消息不能编辑", ex.getMessage());
    }

    private BizMallMessageSaveParam base() {
        BizMallMessageSaveParam param = new BizMallMessageSaveParam();
        param.setTitle("开业通知");
        param.setSummary("摘要");
        param.setContent("<p>正文</p>");
        param.setMessageType("SYSTEM");
        param.setPriority(1);
        param.setJumpType("WAIT");
        param.setSendMode("IMMEDIATE");
        param.setTargetType(0);
        param.setHomePushDisplayType(1);
        param.setHomePushMode(1);
        return param;
    }
}
