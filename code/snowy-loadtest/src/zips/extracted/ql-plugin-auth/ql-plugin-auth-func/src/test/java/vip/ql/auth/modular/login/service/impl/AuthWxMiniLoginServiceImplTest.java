package vip.ql.auth.modular.login.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.modular.login.param.AuthWxMiniLoginParam;
import vip.ql.auth.modular.login.result.AuthWxMiniLoginResult;
import vip.ql.auth.modular.login.service.AuthService;
import vip.ql.auth.modular.login.service.AuthWxMiniClient;
import vip.ql.auth.modular.login.service.AuthWxMiniSession;
import vip.ql.auth.modular.third.entity.AuthThirdUser;
import vip.ql.auth.modular.third.service.AuthThirdService;
import vip.ql.common.exception.CommonException;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthWxMiniLoginServiceImplTest {

    private AuthWxMiniClient wxMiniClient;
    private AuthThirdService authThirdService;
    private AuthService authService;
    private SaBaseLoginUserApi clientLoginUserApi;
    private AuthWxMiniLoginServiceImpl service;

    @BeforeEach
    void setUp() {
        wxMiniClient = mock(AuthWxMiniClient.class);
        authThirdService = mock(AuthThirdService.class);
        authService = mock(AuthService.class);
        clientLoginUserApi = mock(SaBaseLoginUserApi.class);
        service = new AuthWxMiniLoginServiceImpl();
        ReflectionTestUtils.setField(service, "wxMiniClient", wxMiniClient);
        ReflectionTestUtils.setField(service, "authThirdService", authThirdService);
        ReflectionTestUtils.setField(service, "authService", authService);
        ReflectionTestUtils.setField(service, "clientLoginUserApi", clientLoginUserApi);

        AuthWxMiniSession session = new AuthWxMiniSession();
        session.setOpenid("openid-new");
        session.setUnionid("union-1");
        when(wxMiniClient.code2Session("js-code")).thenReturn(session);
        when(authThirdService.list(any(Wrapper.class))).thenReturn(List.of());
        when(authThirdService.getOne(any())).thenReturn(null);
    }

    @Test
    void unionIdMatchesHistoricalUser_logsInWithoutPhone() {
        AuthThirdUser historical = third("third-old", "openid-old", "user-old", hoursAgo(2));
        when(authThirdService.list(any(Wrapper.class))).thenReturn(List.of(historical));
        SaBaseClientLoginUser user = user("user-old", "13800138000");
        when(clientLoginUserApi.getClientUserById("user-old")).thenReturn(user);
        when(authService.doLoginById("user-old", "MINI", "C", "WX_MINI")).thenReturn("token-old");

        AuthWxMiniLoginResult result = service.doLogin(param("js-code"));

        assertEquals("token-old", result.getToken());
        assertFalse(result.getNeedPhone());
        assertFalse(result.getFirstLogin());
        verify(wxMiniClient, never()).getPhoneNumber(any());
        verify(clientLoginUserApi, never()).createClientUserWithPhone(any());
        verify(clientLoginUserApi, never()).createClientUserForWx(any());
        ArgumentCaptor<AuthThirdUser> saved = ArgumentCaptor.forClass(AuthThirdUser.class);
        verify(authThirdService).save(saved.capture());
        assertEquals("openid-new", saved.getValue().getThirdId());
        assertEquals("user-old", saved.getValue().getUserId());
        assertEquals("union-1", saved.getValue().getUnionId());
    }

    @Test
    void unionIdWinsWhenCurrentOpenIdPointsAtAnotherUser() {
        AuthThirdUser historical = third("third-old", "openid-old", "user-old", hoursAgo(5));
        AuthThirdUser current = third("third-new", "openid-new", "user-new", hoursAgo(1));
        when(authThirdService.list(any(Wrapper.class))).thenReturn(List.of(current, historical));
        when(authThirdService.getOne(any())).thenReturn(current);
        SaBaseClientLoginUser oldUser = user("user-old", "13800138000");
        SaBaseClientLoginUser newUser = user("user-new", null);
        when(clientLoginUserApi.getClientUserById("user-old")).thenReturn(oldUser);
        when(clientLoginUserApi.getClientUserById("user-new")).thenReturn(newUser);
        when(authService.doLoginById("user-old", "MINI", "C", "WX_MINI")).thenReturn("token-old");

        AuthWxMiniLoginResult result = service.doLogin(param("js-code"));

        assertEquals("token-old", result.getToken());
        verify(authService, never()).doLoginById(eq("user-new"), any(), any(), any());
        verify(authThirdService).updateById(current);
        assertEquals("user-old", current.getUserId());
        assertEquals("union-1", current.getUnionId());
        verify(clientLoginUserApi, never()).createClientUserForWx(any());
    }

    @Test
    void openIdFallback_writesUnionIdWhenHistoryHasNoUnion() {
        AuthThirdUser current = third("third-new", "openid-new", "user-1", hoursAgo(1));
        current.setUnionId(null);
        when(authThirdService.getOne(any())).thenReturn(current);
        SaBaseClientLoginUser bound = user("user-1", null);
        when(clientLoginUserApi.getClientUserById("user-1")).thenReturn(bound);
        when(authService.doLoginById("user-1", "MINI", "C", "WX_MINI")).thenReturn("token-1");

        AuthWxMiniLoginResult result = service.doLogin(param("js-code"));

        assertEquals("token-1", result.getToken());
        assertFalse(result.getNeedPhone());
        assertEquals("union-1", current.getUnionId());
        verify(wxMiniClient, never()).getPhoneNumber(any());
        verify(clientLoginUserApi, never()).createClientUserWithPhone(any());
        verify(clientLoginUserApi, never()).createClientUserForWx(any());
    }

    @Test
    void newUnion_createsUserWithoutPhoneOrSmsPath() {
        SaBaseClientLoginUser created = user("user-new", null);
        when(created.getNickname()).thenReturn("微信用户");
        when(created.getName()).thenReturn("微信用户");
        when(created.getAvatar()).thenReturn(null);
        when(clientLoginUserApi.createClientUserForWx("union-1")).thenReturn(created);
        when(authService.doLoginById("user-new", "MINI", "C", "WX_MINI")).thenReturn("token-new");

        AuthWxMiniLoginResult result = service.doLogin(param("js-code", "phone-code", "小蓝", null));

        assertEquals("token-new", result.getToken());
        assertFalse(result.getNeedPhone());
        assertTrue(result.getFirstLogin());
        verify(clientLoginUserApi).createClientUserForWx("union-1");
        verify(clientLoginUserApi, never()).createClientUserWithPhone(any());
        verify(wxMiniClient, never()).getPhoneNumber(any());
        verify(clientLoginUserApi).applyClientWxProfile("user-new", "小蓝", null, null);
    }

    @Test
    void generatedAvatar_stillAsksWhenNameIsPlaceholder() {
        AuthThirdUser historical = third("third-old", "openid-old", "user-old", hoursAgo(2));
        when(authThirdService.list(any(Wrapper.class))).thenReturn(List.of(historical));
        SaBaseClientLoginUser fresh = user("user-old", null);
        when(fresh.getNickname()).thenReturn("微信用户");
        when(fresh.getName()).thenReturn("微信用户");
        when(fresh.getAvatar()).thenReturn("data:image/jpeg;base64,generated");
        when(clientLoginUserApi.getClientUserById("user-old")).thenReturn(fresh);
        when(authService.doLoginById("user-old", "MINI", "C", "WX_MINI")).thenReturn("token-old");

        AuthWxMiniLoginResult result = service.doLogin(param("js-code"));

        assertTrue(result.getFirstLogin());
    }

    @Test
    void placeholderProfile_stillAsksForNicknameAndAvatar() {
        AuthThirdUser historical = third("third-old", "openid-old", "user-old", hoursAgo(2));
        when(authThirdService.list(any(Wrapper.class))).thenReturn(List.of(historical));
        SaBaseClientLoginUser fresh = user("user-old", null);
        when(fresh.getNickname()).thenReturn("微信用户");
        when(fresh.getName()).thenReturn("微信用户");
        when(fresh.getAvatar()).thenReturn(null);
        when(clientLoginUserApi.getClientUserById("user-old")).thenReturn(fresh);
        when(authService.doLoginById("user-old", "MINI", "C", "WX_MINI")).thenReturn("token-old");

        AuthWxMiniLoginResult result = service.doLogin(param("js-code"));

        assertTrue(result.getFirstLogin());
        assertEquals("token-old", result.getToken());
        verify(clientLoginUserApi, never()).createClientUserForWx(any());
    }

    @Test
    void profileSubmittedWithLogin_isNotFirstLogin() {
        SaBaseClientLoginUser created = user("user-new", null);
        when(created.getNickname()).thenReturn("微信用户");
        when(created.getName()).thenReturn("微信用户");
        when(created.getAvatar()).thenReturn(null);
        when(clientLoginUserApi.createClientUserForWx("union-1")).thenReturn(created);
        when(authService.doLoginById("user-new", "MINI", "C", "WX_MINI")).thenReturn("token-new");

        AuthWxMiniLoginResult result = service.doLogin(
                param("js-code", null, "小蓝", "data:image/jpeg;base64,aaaa"));

        assertFalse(result.getFirstLogin());
        verify(clientLoginUserApi).applyClientWxProfile("user-new", "小蓝", "data:image/jpeg;base64,aaaa", null);
    }

    @Test
    void missingUnionId_throws() {
        AuthWxMiniSession session = new AuthWxMiniSession();
        session.setOpenid("openid-new");
        session.setUnionid(" ");
        when(wxMiniClient.code2Session("js-code")).thenReturn(session);

        CommonException ex = assertThrows(CommonException.class, () -> service.doLogin(param("js-code")));
        assertEquals("未获取到微信unionid，请确认小程序已绑定微信开放平台", ex.getMessage());
        verify(clientLoginUserApi, never()).createClientUserForWx(any());
    }

    @Test
    void blankJsCode_throws() {
        CommonException ex = assertThrows(CommonException.class, () -> service.doLogin(param(" ")));
        assertEquals("微信登录凭证不能为空", ex.getMessage());
    }

    @Test
    void invalidAvatar_throws() {
        CommonException ex = assertThrows(CommonException.class,
                () -> service.doLogin(param("js-code", null, null, "http://example.com/a.png")));
        assertEquals("请授权微信头像", ex.getMessage());
    }

    private static AuthThirdUser third(String id, String openid, String userId, Date created) {
        AuthThirdUser row = new AuthThirdUser();
        row.setId(id);
        row.setThirdId(openid);
        row.setUserId(userId);
        row.setCategory("WECHAT_MINI");
        row.setUnionId("union-1");
        row.setCreateTime(created);
        return row;
    }

    private static SaBaseClientLoginUser user(String id, String phone) {
        SaBaseClientLoginUser user = mock(SaBaseClientLoginUser.class);
        when(user.getId()).thenReturn(id);
        when(user.getPhone()).thenReturn(phone);
        when(user.getNickname()).thenReturn("会员");
        when(user.getName()).thenReturn("会员");
        when(user.getAvatar()).thenReturn("https://cdn.example/a.png");
        return user;
    }

    private static Date hoursAgo(int hours) {
        return new Date(System.currentTimeMillis() - hours * 3600_000L);
    }

    private AuthWxMiniLoginParam param(String jsCode) {
        return param(jsCode, null, null, null);
    }

    private AuthWxMiniLoginParam param(String jsCode, String phoneCode, String nickname, String avatar) {
        AuthWxMiniLoginParam param = new AuthWxMiniLoginParam();
        param.setJsCode(jsCode);
        param.setPhoneCode(phoneCode);
        param.setNickname(nickname);
        param.setAvatar(avatar);
        return param;
    }
}
