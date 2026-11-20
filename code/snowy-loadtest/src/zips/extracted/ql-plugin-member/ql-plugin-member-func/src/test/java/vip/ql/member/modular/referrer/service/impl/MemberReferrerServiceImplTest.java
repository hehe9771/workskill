package vip.ql.member.modular.referrer.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.api.MallMessageNotifyApi;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.team.result.MemberRebindResult;
import vip.ql.member.modular.team.service.MemberTeamRebindService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.param.MemberUserBindReferrerParam;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MemberReferrerServiceImplTest {

    private MemberReferrerServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberReferrer.class);
        service = spy(new MemberReferrerServiceImpl());
    }

    @Test
    void hasParent_falseWhenNoRecord() {
        doReturn(null).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));

        assertFalse(service.hasParent(1001L));
    }

    @Test
    void hasParent_falseWhenBlankParent() {
        MemberReferrer row = new MemberReferrer();
        row.setUserId(1001L);
        row.setParentUserId(null);
        doReturn(row).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));

        assertFalse(service.hasParent(1001L));
    }

    @Test
    void hasParent_trueWhenParentPresent() {
        MemberReferrer row = new MemberReferrer();
        row.setUserId(1001L);
        row.setParentUserId(176047926L);
        doReturn(row).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));

        assertTrue(service.hasParent(1001L));
    }

    @Test
    void bindIfAbsent_skipsWhenHasParent() {
        doReturn(true).when(service).hasParent(1001L);

        assertFalse(service.bindIfAbsent(1001L, 176047926L));
        verify(service, never()).bindReferrer(any());
    }

    @Test
    void bindIfAbsent_bindsWhenNoParent() {
        doReturn(false).when(service).hasParent(1001L);
        doReturn(new MemberRebindResult()).when(service).bindReferrer(any());

        assertTrue(service.bindIfAbsent(1001L, 176047926L));

        ArgumentCaptor<MemberUserBindReferrerParam> cap =
                ArgumentCaptor.forClass(MemberUserBindReferrerParam.class);
        verify(service).bindReferrer(cap.capture());
        assertEquals(1001L, cap.getValue().getUserId());
        assertEquals(176047926L, cap.getValue().getParentUserId());
    }

    @Test
    void bindIfAbsent_returnsFalseOnBindFailure() {
        doReturn(false).when(service).hasParent(1001L);
        doThrow(new CommonException("绑定推荐人会形成循环关系")).when(service).bindReferrer(any());

        assertFalse(service.bindIfAbsent(1001L, 176047926L));
    }

    @SuppressWarnings("unchecked")
    private ObjectProvider<MallMessageNotifyApi> mockProvider(MallMessageNotifyApi api) {
        ObjectProvider<MallMessageNotifyApi> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(api);
        return provider;
    }

    private void injectNotifyDeps(MemberTeamRebindService rebindService, MemberClientUserMapper clientUserMapper,
                                   ObjectProvider<MallMessageNotifyApi> provider) {
        ReflectionTestUtils.setField(service, "memberTeamRebindService", rebindService);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", clientUserMapper);
        ReflectionTestUtils.setField(service, "mallMessageNotifyApi", provider);
    }

    private MemberClientUser brief(Long id, Integer cid) {
        MemberClientUser user = new MemberClientUser();
        user.setId(id);
        user.setCid(cid);
        return user;
    }

    @Test
    void bindReferrer_notifiesOldReferrerOnParentChange() {
        MemberReferrer row = new MemberReferrer();
        row.setUserId(1001L);
        row.setParentUserId(2002L);
        doReturn(row).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));
        MemberTeamRebindService rebindService = mock(MemberTeamRebindService.class);
        MemberClientUserMapper clientUserMapper = mock(MemberClientUserMapper.class);
        MallMessageNotifyApi api = mock(MallMessageNotifyApi.class);
        injectNotifyDeps(rebindService, clientUserMapper, mockProvider(api));
        MemberRebindResult result = new MemberRebindResult();
        when(rebindService.rebind(1001L, 3003L)).thenReturn(result);
        when(clientUserMapper.selectBriefByIds(anyList())).thenReturn(List.of(brief(1001L, 123456)));

        MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
        param.setUserId(1001L);
        param.setParentUserId(3003L);
        assertSame(result, service.bindReferrer(param));

        verify(api).sendToUser(eq(2002L), eq("团队成员变更通知"),
                eq("您的团队成员（编号：123456）已变更推荐人"), eq("/pages/team/index/index"));
    }

    @Test
    void bindReferrer_skipsNotifyWhenSameParent() {
        MemberReferrer row = new MemberReferrer();
        row.setUserId(1001L);
        row.setParentUserId(2002L);
        doReturn(row).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));
        MemberTeamRebindService rebindService = mock(MemberTeamRebindService.class);
        MallMessageNotifyApi api = mock(MallMessageNotifyApi.class);
        injectNotifyDeps(rebindService, mock(MemberClientUserMapper.class), mockProvider(api));

        MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
        param.setUserId(1001L);
        param.setParentUserId(2002L);
        service.bindReferrer(param);

        verify(rebindService, never()).rebind(any(), any());
        verify(api, never()).sendToUser(any(), any(), any(), any());
    }

    @Test
    void bindReferrer_skipsNotifyOnFirstBind() {
        doReturn(null).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));
        MemberTeamRebindService rebindService = mock(MemberTeamRebindService.class);
        MemberClientUserMapper clientUserMapper = mock(MemberClientUserMapper.class);
        MallMessageNotifyApi api = mock(MallMessageNotifyApi.class);
        injectNotifyDeps(rebindService, clientUserMapper, mockProvider(api));
        when(rebindService.rebind(1001L, 3003L)).thenReturn(new MemberRebindResult());

        MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
        param.setUserId(1001L);
        param.setParentUserId(3003L);
        service.bindReferrer(param);

        verify(api, never()).sendToUser(any(), any(), any(), any());
    }

    @Test
    void bindReferrer_notifyFailureDoesNotBreakBind() {
        MemberReferrer row = new MemberReferrer();
        row.setUserId(1001L);
        row.setParentUserId(2002L);
        doReturn(row).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));
        MemberTeamRebindService rebindService = mock(MemberTeamRebindService.class);
        MemberClientUserMapper clientUserMapper = mock(MemberClientUserMapper.class);
        MallMessageNotifyApi api = mock(MallMessageNotifyApi.class);
        injectNotifyDeps(rebindService, clientUserMapper, mockProvider(api));
        MemberRebindResult result = new MemberRebindResult();
        when(rebindService.rebind(1001L, 3003L)).thenReturn(result);
        when(clientUserMapper.selectBriefByIds(anyList())).thenReturn(List.of(brief(1001L, 123456)));
        doThrow(new RuntimeException("feign down")).when(api).sendToUser(any(), any(), any(), any());

        MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
        param.setUserId(1001L);
        param.setParentUserId(3003L);
        assertSame(result, service.bindReferrer(param));
    }

    @Test
    void bindReferrer_notifySkippedWhenApiUnavailable() {
        MemberReferrer row = new MemberReferrer();
        row.setUserId(1001L);
        row.setParentUserId(2002L);
        doReturn(row).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));
        MemberTeamRebindService rebindService = mock(MemberTeamRebindService.class);
        ObjectProvider<MallMessageNotifyApi> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);
        injectNotifyDeps(rebindService, mock(MemberClientUserMapper.class), provider);
        when(rebindService.rebind(1001L, 3003L)).thenReturn(new MemberRebindResult());

        MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
        param.setUserId(1001L);
        param.setParentUserId(3003L);
        assertNotNull(service.bindReferrer(param));
    }

    @Test
    void bindReferrer_notifyOmitsKeyWhenCidMissing() {
        MemberReferrer row = new MemberReferrer();
        row.setUserId(1001L);
        row.setParentUserId(2002L);
        doReturn(row).when(service).getOne(any(LambdaQueryWrapper.class), eq(false));
        MemberTeamRebindService rebindService = mock(MemberTeamRebindService.class);
        MemberClientUserMapper clientUserMapper = mock(MemberClientUserMapper.class);
        MallMessageNotifyApi api = mock(MallMessageNotifyApi.class);
        injectNotifyDeps(rebindService, clientUserMapper, mockProvider(api));
        when(rebindService.rebind(1001L, 3003L)).thenReturn(new MemberRebindResult());
        when(clientUserMapper.selectBriefByIds(anyList())).thenReturn(List.of(brief(1001L, null)));

        MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
        param.setUserId(1001L);
        param.setParentUserId(3003L);
        service.bindReferrer(param);

        verify(api).sendToUser(eq(2002L), eq("团队成员变更通知"),
                eq("您的团队成员已变更推荐人"), eq("/pages/team/index/index"));
    }
}
