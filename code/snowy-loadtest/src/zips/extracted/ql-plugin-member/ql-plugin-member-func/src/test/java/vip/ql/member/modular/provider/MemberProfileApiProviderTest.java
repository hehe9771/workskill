/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.api.param.MemberClientRealnameParam;
import vip.ql.member.api.param.MemberClientUserExtParam;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.modular.referrer.service.MemberReferrerService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberProfileApiProviderTest {

    private MemberUserIdResolveSupport support;
    private MemberUserExtService extService;
    private MemberClientUserMapper clientUserMapper;
    private MemberClientUserExtMapper clientUserExtMapper;
    private MemberReferrerService referrerService;
    private MemberProfileApiProvider provider;

    @BeforeEach
    void setUp() {
        support = mock(MemberUserIdResolveSupport.class);
        extService = mock(MemberUserExtService.class);
        clientUserMapper = mock(MemberClientUserMapper.class);
        clientUserExtMapper = mock(MemberClientUserExtMapper.class);
        referrerService = mock(MemberReferrerService.class);
        provider = new MemberProfileApiProvider();
        ReflectionTestUtils.setField(provider, "memberUserIdResolveSupport", support);
        ReflectionTestUtils.setField(provider, "memberUserExtService", extService);
        ReflectionTestUtils.setField(provider, "memberClientUserMapper", clientUserMapper);
        ReflectionTestUtils.setField(provider, "memberClientUserExtMapper", clientUserExtMapper);
        ReflectionTestUtils.setField(provider, "memberReferrerService", referrerService);
    }

    @Test
    void resolveDelegates() {
        when(support.resolveToInternalIdLong("88")).thenReturn(1001L);
        assertEquals(1001L, provider.resolveToInternalIdLong("88"));
    }

    @Test
    void getSnapshotCopiesRoleCodesJsonAndBoundServiceProviderId() {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(9L);
        ext.setRoleCodesJson("[{\"code\":\"providerB\"}]");
        ext.setBoundServiceProviderId(77L);
        ext.setIdentityTag("SERVICE_PROVIDER");
        when(extService.getById(9L)).thenReturn(ext);
        when(clientUserMapper.selectById(9L)).thenReturn(new MemberClientUser());
        when(referrerService.getOne(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq(false)))
                .thenReturn(null);

        MemberProfileSnapshot snap = provider.getSnapshot(9L);
        assertEquals("[{\"code\":\"providerB\"}]", snap.getRoleCodesJson());
        assertEquals(77L, snap.getBoundServiceProviderId());
    }

    @Test
    void freezeClientUserSetsDisable() {
        MemberClientUser user = new MemberClientUser();
        user.setId(9L);
        user.setUserStatus("ENABLE");
        when(clientUserMapper.selectById(9L)).thenReturn(user);
        provider.freezeClientUser(9L);
        verify(clientUserMapper).updateById(user);
        assertEquals("DISABLE", user.getUserStatus());
    }

    @Test
    void freezeClientUserSkipsAlreadyDisabled() {
        MemberClientUser user = new MemberClientUser();
        user.setId(9L);
        user.setUserStatus("DISABLE");
        when(clientUserMapper.selectById(9L)).thenReturn(user);
        provider.freezeClientUser(9L);
        verify(clientUserMapper, never()).updateById(any());
    }

    @Test
    void updateClientRealnameWritesNameAndIdCard() {
        MemberClientUser user = new MemberClientUser();
        user.setId(9L);
        when(clientUserMapper.selectById(9L)).thenReturn(user);
        MemberClientRealnameParam param = new MemberClientRealnameParam();
        param.setUserId(9L);
        param.setRealName("张三");
        param.setIdCardType("身份证");
        param.setIdCardNumber("110101199001011234");
        provider.updateClientRealname(param);
        verify(clientUserMapper).updateById(user);
        assertEquals("张三", user.getName());
        assertEquals("身份证", user.getIdCardType());
        assertEquals("110101199001011234", user.getIdCardNumber());
    }

    @Test
    void getOrCreateClientUserExtInsertsWhenMissing() {
        when(clientUserExtMapper.selectOne(any())).thenReturn(null);
        MemberClientUserExtParam view = provider.getOrCreateClientUserExt(9L);
        ArgumentCaptor<MemberClientUserExt> cap = ArgumentCaptor.forClass(MemberClientUserExt.class);
        verify(clientUserExtMapper).insert(cap.capture());
        assertEquals(9L, cap.getValue().getUserId());
        assertEquals("SYSTEM_REGISTER", cap.getValue().getSourceFromType());
        assertEquals("none", cap.getValue().getRealnameStatus());
        assertEquals(9L, view.getUserId());
        assertEquals("none", view.getRealnameStatus());
    }

    @Test
    void getOrCreateClientUserExtReturnsExisting() {
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setUserId(9L);
        ext.setPayeeAccountsJson("[{\"id\":\"a\"}]");
        ext.setEnterpriseJson("{\"status\":\"pending\"}");
        ext.setContractsJson("[{\"id\":\"c\"}]");
        ext.setIdCardFrontUrl("front");
        ext.setRealnameStatus("");
        when(clientUserExtMapper.selectOne(any())).thenReturn(ext);
        MemberClientUserExtParam view = provider.getOrCreateClientUserExt(9L);
        verify(clientUserExtMapper, never()).insert(any());
        assertEquals("[{\"id\":\"a\"}]", view.getPayeeAccountsJson());
        assertEquals("{\"status\":\"pending\"}", view.getEnterpriseJson());
        assertEquals("[{\"id\":\"c\"}]", view.getContractsJson());
        assertEquals("front", view.getIdCardFrontUrl());
        assertEquals("none", view.getRealnameStatus());
    }

    @Test
    void upsertClientUserExtWritesPayeeRealnamePhotosEnterpriseAndContracts() {
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setId(1L);
        ext.setUserId(9L);
        ext.setSourceFromType("SYSTEM_REGISTER");
        when(clientUserExtMapper.selectOne(any())).thenReturn(ext);

        Date submitTime = new Date();
        MemberClientUserExtParam param = new MemberClientUserExtParam();
        param.setUserId(9L);
        param.setPayeeAccountsJson("[{\"id\":\"p1\"}]");
        param.setRealnameStatus("pending");
        param.setIdCardFrontUrl("front");
        param.setIdCardBackUrl("back");
        param.setRealnameSubmitTime(submitTime);
        param.setEnterpriseJson("{\"status\":\"pending\"}");
        param.setContractsJson("[{\"id\":\"c1\"}]");
        provider.upsertClientUserExt(param);

        ArgumentCaptor<MemberClientUserExt> cap = ArgumentCaptor.forClass(MemberClientUserExt.class);
        verify(clientUserExtMapper).updateById(cap.capture());
        MemberClientUserExt saved = cap.getValue();
        assertEquals("[{\"id\":\"p1\"}]", saved.getPayeeAccountsJson());
        assertEquals("pending", saved.getRealnameStatus());
        assertEquals("front", saved.getIdCardFrontUrl());
        assertEquals("back", saved.getIdCardBackUrl());
        assertNotNull(saved.getRealnameSubmitTime());
        assertEquals("{\"status\":\"pending\"}", saved.getEnterpriseJson());
        assertEquals("[{\"id\":\"c1\"}]", saved.getContractsJson());
    }
}
