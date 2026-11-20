package vip.ql.member.modular.provider;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.api.param.MemberRoleApplyCertSyncParam;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.role.modular.portal.settings.result.EnterpriseDetailResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MemberRoleApplyCertSyncApiProviderTest {

    private MemberClientUserMapper userMapper;
    private MemberClientUserExtMapper extMapper;
    private MemberRoleApplyCertSyncApiProvider provider;

    @BeforeEach
    void setUp() {
        userMapper = mock(MemberClientUserMapper.class);
        extMapper = mock(MemberClientUserExtMapper.class);
        provider = new MemberRoleApplyCertSyncApiProvider();
        ReflectionTestUtils.setField(provider, "memberClientUserMapper", userMapper);
        ReflectionTestUtils.setField(provider, "memberClientUserExtMapper", extMapper);
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setId(4001L);
        ext.setUserId(1L);
        when(extMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(ext);
        MemberClientUser user = new MemberClientUser();
        user.setId(1L);
        when(userMapper.selectById(1L)).thenReturn(user);
    }

    private MemberRoleApplyCertSyncParam base() {
        MemberRoleApplyCertSyncParam p = new MemberRoleApplyCertSyncParam();
        p.setUserId(1L);
        return p;
    }

    @Test
    void companyAuditingWritesPendingEnterprise() {
        MemberRoleApplyCertSyncParam p = base();
        p.setApplyType("company");
        p.setRoleStatus("auditing");
        p.setCompanyName("老王公司");
        p.setCreditCode("4u3243242u34");
        p.setLicenseUrl("https://lic/a.png");
        provider.sync(p);
        ArgumentCaptor<MemberClientUserExt> cap = ArgumentCaptor.forClass(MemberClientUserExt.class);
        verify(extMapper).updateById(cap.capture());
        EnterpriseDetailResult ent = JSONUtil.toBean(cap.getValue().getEnterpriseJson(), EnterpriseDetailResult.class);
        assertEquals("pending", ent.getStatus());
        assertEquals("老王公司", ent.getCompanyName());
        assertEquals("4u3243242u34", ent.getCreditCode());
        assertEquals("https://lic/a.png", ent.getLicenseUrl());
        assertNotNull(ent.getSubmitTime());
    }

    @Test
    void personalAuditingWritesPendingRealname() {
        MemberRoleApplyCertSyncParam p = base();
        p.setApplyType("personal");
        p.setRoleStatus("auditing");
        p.setRealName("王老五");
        p.setIdCardNumber("110101199001011234");
        p.setIdCardImage("https://id/front.png");
        provider.sync(p);
        ArgumentCaptor<MemberClientUser> userCap = ArgumentCaptor.forClass(MemberClientUser.class);
        verify(userMapper).updateById(userCap.capture());
        assertEquals("王老五", userCap.getValue().getName());
        assertEquals("110101199001011234", userCap.getValue().getIdCardNumber());
        assertEquals("身份证", userCap.getValue().getIdCardType());
        ArgumentCaptor<MemberClientUserExt> extCap = ArgumentCaptor.forClass(MemberClientUserExt.class);
        verify(extMapper).updateById(extCap.capture());
        assertEquals("pending", extCap.getValue().getRealnameStatus());
        assertEquals("https://id/front.png", extCap.getValue().getIdCardFrontUrl());
        assertEquals("https://id/front.png", extCap.getValue().getIdCardBackUrl());
    }

    @Test
    void personalSyncWithMissingUserDoesNotWriteExt() {
        when(userMapper.selectById(1L)).thenReturn(null);
        MemberRoleApplyCertSyncParam p = base();
        p.setApplyType("personal");
        p.setRoleStatus("auditing");
        p.setRealName("王老五");
        p.setIdCardNumber("110101199001011234");
        provider.sync(p);
        verify(extMapper, never()).insert(any());
        verify(extMapper, never()).updateById(any());
    }

    @Test
    void auditPassApprovesEnterprise() {
        MemberRoleApplyCertSyncParam p = base();
        p.setApplyType("company");
        p.setRoleStatus("active");
        p.setCompanyName("老王公司");
        p.setCreditCode("4u3243242u34");
        provider.sync(p);
        ArgumentCaptor<MemberClientUserExt> cap = ArgumentCaptor.forClass(MemberClientUserExt.class);
        verify(extMapper).updateById(cap.capture());
        assertEquals("approved", JSONUtil.toBean(cap.getValue().getEnterpriseJson(), EnterpriseDetailResult.class).getStatus());
    }

    @Test
    void auditRejectRejectsWithReason() {
        MemberRoleApplyCertSyncParam p = base();
        p.setApplyType("company");
        p.setRoleStatus("rejected");
        p.setRejectReason("执照不清");
        p.setCompanyName("老王公司");
        p.setCreditCode("x");
        provider.sync(p);
        ArgumentCaptor<MemberClientUserExt> cap = ArgumentCaptor.forClass(MemberClientUserExt.class);
        verify(extMapper).updateById(cap.capture());
        EnterpriseDetailResult ent = JSONUtil.toBean(cap.getValue().getEnterpriseJson(), EnterpriseDetailResult.class);
        assertEquals("rejected", ent.getStatus());
        assertEquals("执照不清", ent.getRejectReason());
    }

    @Test
    void pendingResyncClearsPreviousEnterpriseAuditTime() {
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setId(4001L);
        ext.setUserId(1L);
        EnterpriseDetailResult approved = new EnterpriseDetailResult();
        approved.setStatus("approved");
        approved.setAuditTime(cn.hutool.core.date.DateUtil.now());
        ext.setEnterpriseJson(JSONUtil.toJsonStr(approved));
        when(extMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(ext);

        MemberRoleApplyCertSyncParam rejected = base();
        rejected.setApplyType("company");
        rejected.setRoleStatus("rejected");
        rejected.setCompanyName("老王公司");
        rejected.setCreditCode("4u3243242u34");
        rejected.setRejectReason("执照不清");
        provider.sync(rejected);
        EnterpriseDetailResult rejectedResult = JSONUtil.toBean(ext.getEnterpriseJson(), EnterpriseDetailResult.class);
        assertNotNull(rejectedResult.getAuditTime());

        clearInvocations(extMapper);
        MemberRoleApplyCertSyncParam pending = base();
        pending.setApplyType("company");
        pending.setRoleStatus("auditing");
        pending.setCompanyName("老王公司");
        pending.setCreditCode("4u3243242u34");
        provider.sync(pending);

        EnterpriseDetailResult pendingResult = JSONUtil.toBean(ext.getEnterpriseJson(), EnterpriseDetailResult.class);
        assertEquals("pending", pendingResult.getStatus());
        assertNull(pendingResult.getAuditTime());
    }

    @Test
    void malformedEnterpriseJsonStillWritesPending() {
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setId(4001L);
        ext.setUserId(1L);
        ext.setEnterpriseJson("{not-json");
        when(extMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(ext);

        MemberRoleApplyCertSyncParam pending = base();
        pending.setApplyType("company");
        pending.setRoleStatus("auditing");
        pending.setCompanyName("老王公司");
        pending.setCreditCode("4u3243242u34");

        assertDoesNotThrow(() -> provider.sync(pending));
        verify(extMapper).updateById(ext);
        EnterpriseDetailResult result = JSONUtil.toBean(ext.getEnterpriseJson(), EnterpriseDetailResult.class);
        assertEquals("pending", result.getStatus());
    }

    @Test
    void approvedNotDowngradedByPending() {
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setId(4001L);
        ext.setUserId(1L);
        ext.setEnterpriseJson("{\"status\":\"approved\",\"companyName\":\"已认证公司\",\"creditCode\":\"1\"}");
        when(extMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(ext);
        MemberRoleApplyCertSyncParam p = base();
        p.setApplyType("company");
        p.setRoleStatus("auditing");
        p.setCompanyName("新公司");
        p.setCreditCode("2");
        provider.sync(p);
        verify(extMapper, never()).updateById(any());
    }

    @Test
    void incompleteCompanySkipped() {
        MemberRoleApplyCertSyncParam p = base();
        p.setApplyType("company");
        p.setRoleStatus("auditing");
        p.setCompanyName("只有名称");
        provider.sync(p);
        verify(extMapper, never()).updateById(any());
        verify(userMapper, never()).updateById(any());
    }

    @Test
    void closedStatusSkipped() {
        MemberRoleApplyCertSyncParam p = base();
        p.setApplyType("company");
        p.setRoleStatus("closed");
        p.setCompanyName("老王公司");
        p.setCreditCode("1");
        provider.sync(p);
        verify(extMapper, never()).updateById(any());
    }
}
