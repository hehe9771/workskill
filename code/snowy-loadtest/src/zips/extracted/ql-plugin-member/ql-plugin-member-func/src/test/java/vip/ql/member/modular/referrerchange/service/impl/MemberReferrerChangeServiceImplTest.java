package vip.ql.member.modular.referrerchange.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.referrer.service.MemberReferrerService;
import org.dromara.trans.service.impl.TransService;
import vip.ql.member.modular.referrerchange.entity.MemberReferrerChange;
import vip.ql.member.modular.referrerchange.enums.MemberReferrerChangeStatusEnum;
import vip.ql.member.modular.referrerchange.result.MemberReferrerChangeView;
import vip.ql.member.modular.team.service.MemberReferrerChainHelper;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.param.MemberUserBindReferrerParam;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberReferrerChangeServiceImplTest {

    private static final Long USER_ID = 1001L;
    private static final Long PARENT_ID = 2002L;
    private static final Long NEW_PARENT_ID = 3003L;

    private MemberReferrerChangeServiceImpl service;
    private MemberClientUserMapper clientUserMapper;
    private MemberReferrerMapper referrerMapper;
    private MemberReferrerService referrerService;
    private MemberReferrerChainHelper chainHelper;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), MemberReferrer.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberReferrerChange.class);
        service = org.mockito.Mockito.spy(new MemberReferrerChangeServiceImpl());
        clientUserMapper = mock(MemberClientUserMapper.class);
        referrerMapper = mock(MemberReferrerMapper.class);
        referrerService = mock(MemberReferrerService.class);
        chainHelper = mock(MemberReferrerChainHelper.class);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", clientUserMapper);
        ReflectionTestUtils.setField(service, "memberReferrerMapper", referrerMapper);
        ReflectionTestUtils.setField(service, "memberReferrerService", referrerService);
        ReflectionTestUtils.setField(service, "chainHelper", chainHelper);
        when(chainHelper.wouldCreateCycle(any(), any())).thenReturn(false);
    }

    @Test
    void bindByKeyword_bindsWhenNoParent() {
        when(referrerService.hasParent(USER_ID)).thenReturn(false);
        when(clientUserMapper.selectByKeywordIgnoreTenant(eq("3003"), eq(3003), anyString())).thenReturn(user(NEW_PARENT_ID));

        service.bindByKeyword(USER_ID, "3003");

        ArgumentCaptor<MemberUserBindReferrerParam> captor = ArgumentCaptor.forClass(MemberUserBindReferrerParam.class);
        verify(referrerService).bindReferrer(captor.capture());
        assertEquals(USER_ID, captor.getValue().getUserId());
        assertEquals(NEW_PARENT_ID, captor.getValue().getParentUserId());
    }

    @Test
    void bindByKeyword_rejectsWhenAlreadyHasParent() {
        when(referrerService.hasParent(USER_ID)).thenReturn(true);

        CommonException ex = assertThrows(CommonException.class, () -> service.bindByKeyword(USER_ID, "3003"));

        assertEquals("已有推荐人，更改需要提交审核", ex.getMessage());
        verify(referrerService, never()).bindReferrer(any());
    }

    @Test
    void submitChange_savesPendingWhenParentExists() {
        MemberReferrer referrer = new MemberReferrer();
        referrer.setUserId(USER_ID);
        referrer.setParentUserId(PARENT_ID);
        when(referrerMapper.selectOne(any())).thenReturn(referrer);
        doReturn(0L).when(service).count(any(Wrapper.class));
        doReturn(true).when(service).save(any(MemberReferrerChange.class));
        when(clientUserMapper.selectByKeywordIgnoreTenant(eq("13800000000"), isNull(), anyString()))
                .thenReturn(user(NEW_PARENT_ID));

        service.submitChange(USER_ID, "13800000000");

        ArgumentCaptor<MemberReferrerChange> captor = ArgumentCaptor.forClass(MemberReferrerChange.class);
        verify(service).save(captor.capture());
        assertEquals(USER_ID, captor.getValue().getUserId());
        assertEquals(PARENT_ID, captor.getValue().getOldParentUserId());
        assertEquals(NEW_PARENT_ID, captor.getValue().getNewParentUserId());
        assertEquals(MemberReferrerChangeStatusEnum.PENDING.getValue(), captor.getValue().getStatus());
    }

    @Test
    void submitChange_rejectsWhenNoParent() {
        when(referrerMapper.selectOne(any())).thenReturn(null);

        CommonException ex = assertThrows(CommonException.class, () -> service.submitChange(USER_ID, "3003"));

        assertEquals("当前没有推荐人，请直接绑定", ex.getMessage());
        verify(service, never()).save(any());
    }

    @Test
    void submitChange_rejectsDuplicatePending() {
        MemberReferrer referrer = new MemberReferrer();
        referrer.setParentUserId(PARENT_ID);
        when(referrerMapper.selectOne(any())).thenReturn(referrer);
        doReturn(1L).when(service).count(any(Wrapper.class));

        CommonException ex = assertThrows(CommonException.class, () -> service.submitChange(USER_ID, "3003"));

        assertEquals("已有待审核的推荐人变更", ex.getMessage());
        verify(service, never()).save(any());
    }

    @Test
    void toViews_fillsAuditLogApproverAndTime() {
        Date auditTime = new Date();
        MemberReferrerChange passed = change(1L, MemberReferrerChangeStatusEnum.PASS.getValue(), null, auditTime);
        MemberReferrerChange rejected = change(2L, MemberReferrerChangeStatusEnum.REJECT.getValue(), "资料不符", auditTime);
        MemberReferrerChange pending = change(3L, MemberReferrerChangeStatusEnum.PENDING.getValue(), null, null);
        pending.setAuditUser(null);

        when(clientUserMapper.selectBriefByIds(any())).thenReturn(List.of(
                brief(USER_ID, 10001),
                brief(PARENT_ID, 20002),
                brief(NEW_PARENT_ID, 30003)));
        TransService transService = mock(TransService.class);
        doAnswer(invocation -> {
            List<?> rows = invocation.getArgument(0);
            for (Object row : rows) {
                MemberReferrerChange change = (MemberReferrerChange) row;
                if (change.getAuditUser() != null) {
                    change.setAuditUserName("审核员");
                }
            }
            return null;
        }).when(transService).transBatch(anyList());
        ReflectionTestUtils.setField(service, "transService", transService);

        @SuppressWarnings("unchecked")
        List<MemberReferrerChangeView> views = ReflectionTestUtils.invokeMethod(service, "toViews",
                List.of(passed, rejected, pending));

        assertEquals("通过", views.get(0).getAuditLog());
        assertEquals("审核员", views.get(0).getAuditUserName());
        assertEquals(auditTime, views.get(0).getAuditTime());
        assertEquals("驳回：资料不符", views.get(1).getAuditLog());
        assertEquals("审核员", views.get(1).getAuditUserName());
        assertEquals(null, views.get(2).getAuditLog());
        assertEquals(null, views.get(2).getAuditUserName());
    }

    private MemberReferrerChange change(Long id, String status, String reason, Date auditTime) {
        MemberReferrerChange row = new MemberReferrerChange();
        row.setId(id);
        row.setUserId(USER_ID);
        row.setOldParentUserId(PARENT_ID);
        row.setNewParentUserId(NEW_PARENT_ID);
        row.setStatus(status);
        row.setRejectReason(reason);
        row.setAuditUser(auditTime == null ? null : "sys-1");
        row.setAuditTime(auditTime);
        return row;
    }

    private MemberClientUser brief(Long id, int cid) {
        MemberClientUser user = user(id);
        user.setCid(cid);
        user.setNickname("用户" + cid);
        return user;
    }

    private MemberClientUser user(Long id) {
        MemberClientUser user = new MemberClientUser();
        user.setId(id);
        return user;
    }
}
