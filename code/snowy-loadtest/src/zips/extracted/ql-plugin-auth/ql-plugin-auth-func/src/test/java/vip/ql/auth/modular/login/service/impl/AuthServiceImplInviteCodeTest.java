package vip.ql.auth.modular.login.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.modular.login.param.AuthRegisterParam;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceImplInviteCodeTest {

    private SaBaseLoginUserApi clientLoginUserApi;
    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        clientLoginUserApi = mock(SaBaseLoginUserApi.class);
        service = new AuthServiceImpl();
        ReflectionTestUtils.setField(service, "clientLoginUserApi", clientLoginUserApi);
    }

    @Test
    void resolve_prefersParentUserId() {
        AuthRegisterParam param = new AuthRegisterParam();
        param.setParentUserId("parent-1");
        param.setInviteCode("alice");

        String resolved = ReflectionTestUtils.invokeMethod(service, "resolveClientParentUserId", param);

        assertEquals("parent-1", resolved);
    }

    @Test
    void resolve_inviteCodeToUserId() {
        AuthRegisterParam param = new AuthRegisterParam();
        param.setInviteCode("alice");
        SaBaseClientLoginUser inviter = mock(SaBaseClientLoginUser.class);
        when(inviter.getId()).thenReturn("uid-alice");
        when(clientLoginUserApi.getClientUserByAccount("alice")).thenReturn(inviter);

        String resolved = ReflectionTestUtils.invokeMethod(service, "resolveClientParentUserId", param);

        assertEquals("uid-alice", resolved);
    }

    @Test
    void resolve_invalidInviteCode_throws() {
        AuthRegisterParam param = new AuthRegisterParam();
        param.setInviteCode("nobody");
        when(clientLoginUserApi.getClientUserByAccount("nobody")).thenReturn(null);

        CommonException ex = assertThrows(CommonException.class,
                () -> ReflectionTestUtils.invokeMethod(service, "resolveClientParentUserId", param));
        assertEquals("邀请码无效", ex.getMessage());
    }

    @Test
    void resolve_blankInvite_returnsNull() {
        AuthRegisterParam param = new AuthRegisterParam();
        param.setInviteCode("  ");

        assertNull(ReflectionTestUtils.invokeMethod(service, "resolveClientParentUserId", param));
    }
}
