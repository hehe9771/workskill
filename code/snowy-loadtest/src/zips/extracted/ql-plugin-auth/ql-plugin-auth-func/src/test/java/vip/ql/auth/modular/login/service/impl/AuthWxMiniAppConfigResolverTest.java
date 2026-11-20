package vip.ql.auth.modular.login.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.auth.modular.login.mapper.AuthWxMiniRoutineConfigMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.dev.api.DevConfigApi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthWxMiniAppConfigResolverTest {

    private AuthWxMiniRoutineConfigMapper routineConfigMapper;
    private DevConfigApi devConfigApi;
    private AuthWxMiniAppConfigResolver resolver;

    @BeforeEach
    void setUp() {
        routineConfigMapper = mock(AuthWxMiniRoutineConfigMapper.class);
        devConfigApi = mock(DevConfigApi.class);
        resolver = new AuthWxMiniAppConfigResolver();
        ReflectionTestUtils.setField(resolver, "routineConfigMapper", routineConfigMapper);
        ReflectionTestUtils.setField(resolver, "devConfigApi", devConfigApi);
        when(devConfigApi.getValueByKey("QL_WX_MINI_APP_ID")).thenReturn(null);
        when(devConfigApi.getValueByKey("QL_WX_MINI_APP_SECRET")).thenReturn(null);
        when(devConfigApi.getValueByKey("QL_PAY_WX_APP_ID")).thenReturn("微信小程序AppId");
        when(devConfigApi.getValueByKey("QL_PAY_WX_APP_SECRET")).thenReturn("微信小程序AppSecret");
    }

    @Test
    void prefersRoutineFormConfigOverDevConfigPlaceholders() {
        when(routineConfigMapper.selectRoutineSetValue()).thenReturn(
                "{\"routineAppId\":\"wx1234567890abcdef\",\"routineAppsecret\":\"routine-secret\"}");

        assertEquals("wx1234567890abcdef", resolver.requireAppId());
        assertEquals("routine-secret", resolver.requireAppSecret());
    }

    @Test
    void fallsBackToDevConfigWhenRoutineMissing() {
        when(routineConfigMapper.selectRoutineSetValue()).thenReturn(null);
        when(devConfigApi.getValueByKey("QL_WX_MINI_APP_ID")).thenReturn("wxabcdef1234567890");
        when(devConfigApi.getValueByKey("QL_WX_MINI_APP_SECRET")).thenReturn("dev-secret");

        assertEquals("wxabcdef1234567890", resolver.requireAppId());
        assertEquals("dev-secret", resolver.requireAppSecret());
    }

    @Test
    void rejectsPlaceholderPayConfig() {
        when(routineConfigMapper.selectRoutineSetValue()).thenReturn("{}");

        CommonException appIdEx = assertThrows(CommonException.class, resolver::requireAppId);
        assertEquals("未配置微信小程序AppId", appIdEx.getMessage());
        CommonException secretEx = assertThrows(CommonException.class, resolver::requireAppSecret);
        assertEquals("未配置微信小程序AppSecret", secretEx.getMessage());
    }
}
