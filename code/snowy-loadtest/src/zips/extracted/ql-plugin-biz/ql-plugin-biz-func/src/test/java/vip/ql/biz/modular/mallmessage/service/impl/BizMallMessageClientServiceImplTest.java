/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessage;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessageRead;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessageTarget;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageMapper;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageReadMapper;
import vip.ql.biz.modular.mallmessage.mapper.BizMallMessageTargetMapper;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageClientPageParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageIdParam;
import vip.ql.common.exception.CommonException;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BizMallMessageClientServiceImplTest {

    @Mock
    private BizMallMessageMapper bizMallMessageMapper;
    @Mock
    private BizMallMessageTargetMapper bizMallMessageTargetMapper;
    @Mock
    private BizMallMessageReadMapper bizMallMessageReadMapper;
    @Mock
    private MemberProfileApi memberProfileApi;

    @InjectMocks
    private BizMallMessageClientServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), BizMallMessage.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), BizMallMessageRead.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), BizMallMessageTarget.class);
        MemberProfileSnapshot snapshot = new MemberProfileSnapshot();
        snapshot.setUserId(8L);
        snapshot.setBenefitLevel("GOLD");
        snapshot.setIdentityTag("MEMBER");
        when(memberProfileApi.getSnapshot(8L)).thenReturn(snapshot);
    }

    @Test
    void futureSendTimeAndWithdrawnAreNotOnTheClientPage() {
        Date now = new Date();
        BizMallMessage future = published(1L, new Date(now.getTime() + 86_400_000L));
        BizMallMessage withdrawn = published(2L, new Date(now.getTime() - 86_400_000L));
        withdrawn.setStatus(50);
        BizMallMessage visible = published(3L, new Date(now.getTime() - 60_000L));
        when(bizMallMessageMapper.selectList(any())).thenReturn(List.of(future, withdrawn, visible));
        when(bizMallMessageReadMapper.selectList(any())).thenReturn(List.of());

        var page = service.page(8L, new BizMallMessageClientPageParam());

        assertEquals(List.of(3L), page.getRecords().stream().map(BizMallMessage::getId).toList());
        assertTrue(page.getRecords().stream().noneMatch(item -> item.getStatus() != null && item.getStatus() == 50));
    }

    @Test
    void openingDetailTwiceDoesNotInsertASecondReadRow() {
        BizMallMessage message = published(7L, new Date(System.currentTimeMillis() - 60_000L));
        when(bizMallMessageMapper.selectById(7L)).thenReturn(message);
        when(bizMallMessageReadMapper.selectCount(any())).thenReturn(0L, 1L, 1L);
        when(bizMallMessageReadMapper.insert(any(BizMallMessageRead.class))).thenReturn(1);
        BizMallMessageIdParam param = new BizMallMessageIdParam();
        param.setId(7L);

        service.detail(8L, param);
        service.detail(8L, param);

        verify(bizMallMessageReadMapper, times(1)).insert(any(BizMallMessageRead.class));
        assertEquals(1, message.getReadCount());
    }

    @Test
    void clientPageOmitsTargetIdsForTargetedMessages() {
        Date now = new Date();
        BizMallMessage targeted = published(4L, new Date(now.getTime() - 60_000L));
        targeted.setTargetType(10);
        when(bizMallMessageMapper.selectList(any())).thenReturn(List.of(targeted));
        when(bizMallMessageTargetMapper.selectList(any())).thenReturn(List.of(
                target(4L, "GOLD"),
                target(4L, "SILVER")));
        when(bizMallMessageReadMapper.selectList(any())).thenReturn(List.of());

        var page = service.page(8L, new BizMallMessageClientPageParam());

        assertEquals(List.of(4L), page.getRecords().stream().map(BizMallMessage::getId).toList());
        assertNull(page.getRecords().get(0).getTargetIds());
    }

    @Test
    void homePushReturnsEveryEligibleMessageNewestFirst() {
        Date now = new Date();
        BizMallMessage older = push(11L, new Date(now.getTime() - 120_000L), 2, "{\"type\":1,\"popupCycle\":1}", null);
        BizMallMessage newer = push(12L, new Date(now.getTime() - 60_000L), 2, "{\"type\":2,\"popupCycle\":1}", null);
        BizMallMessage low = push(13L, new Date(now.getTime() - 30_000L), 1, null, null);
        BizMallMessage expired = push(14L, new Date(now.getTime() - 30_000L), 2, "{\"type\":1,\"popupCycle\":1}", new Date(now.getTime() - 1_000L));
        when(bizMallMessageMapper.selectList(any())).thenReturn(List.of(older, newer, low, expired));
        when(bizMallMessageReadMapper.selectList(any())).thenReturn(List.of());

        List<BizMallMessage> result = service.homePush(8L);

        assertEquals(List.of(12L, 11L), result.stream().map(BizMallMessage::getId).toList());
        assertNull(result.get(0).getTargetIds());
    }

    @Test
    void withdrawnDetailIsNotReturned() {
        BizMallMessage message = published(9L, new Date(System.currentTimeMillis() - 60_000L));
        message.setStatus(50);
        when(bizMallMessageMapper.selectById(9L)).thenReturn(message);
        BizMallMessageIdParam param = new BizMallMessageIdParam();
        param.setId(9L);

        CommonException error = assertThrows(CommonException.class, () -> service.detail(8L, param));

        assertEquals("消息不存在", error.getMessage());
        verify(bizMallMessageReadMapper, never()).insert(any(BizMallMessageRead.class));
    }

    private static BizMallMessageTarget target(Long messageId, String targetValue) {
        BizMallMessageTarget row = new BizMallMessageTarget();
        row.setMessageId(messageId);
        row.setTargetValue(targetValue);
        return row;
    }

    private static BizMallMessage published(Long id, Date sendTime) {
        return push(id, sendTime, 1, null, null);
    }

    private static BizMallMessage push(Long id, Date sendTime, int priority, String docParam, Date popupExpireTime) {
        BizMallMessage message = new BizMallMessage();
        message.setId(id);
        message.setStatus(30);
        message.setTargetType(0);
        message.setSendTime(sendTime);
        message.setPriority(priority);
        message.setDocParam(docParam);
        message.setPopupExpireTime(popupExpireTime);
        return message;
    }
}
