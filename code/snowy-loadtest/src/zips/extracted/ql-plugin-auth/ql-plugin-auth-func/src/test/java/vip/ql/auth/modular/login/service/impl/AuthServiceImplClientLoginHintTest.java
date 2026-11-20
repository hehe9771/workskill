package vip.ql.auth.modular.login.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceImplClientLoginHintTest {

    private final AuthServiceImpl service = new AuthServiceImpl();

    @Test
    void blankPasswordTellsUserToSetOne() {
        CommonException ex = assertThrows(CommonException.class,
                () -> ReflectionTestUtils.invokeMethod(service, "assertClientPasswordConfigured", "  "));
        assertEquals("您还没有设置密码", ex.getMessage());
    }

    @Test
    void configuredPasswordPasses() {
        ReflectionTestUtils.invokeMethod(service, "assertClientPasswordConfigured", "stored-hash");
    }

    @Test
    void appPhoneWithoutUserUsesMiniProgramHint() {
        CommonException ex = ReflectionTestUtils.invokeMethod(service, "unboundClientPhone", "APP", "13800138000");
        assertEquals("暂时没有这个账号，需进入溪盟体验电商小程序授权登录后绑定手机号码才可以登录", ex.getMessage());
    }

    @Test
    void otherDeviceKeepsPhoneMissingMessage() {
        CommonException ex = ReflectionTestUtils.invokeMethod(service, "unboundClientPhone", "PC", "13800138000");
        assertEquals("手机号码：13800138000不存在对应用户", ex.getMessage());
    }
}
