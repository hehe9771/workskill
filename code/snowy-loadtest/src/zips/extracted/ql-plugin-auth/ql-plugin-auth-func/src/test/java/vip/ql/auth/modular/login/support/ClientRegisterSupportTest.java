package vip.ql.auth.modular.login.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientRegisterSupportTest {

    @Test
    void onlyCRequiresSmsOtp() {
        assertTrue(ClientRegisterSupport.requiresSmsOtp("C"));
        assertFalse(ClientRegisterSupport.requiresSmsOtp("B"));
        assertFalse(ClientRegisterSupport.requiresSmsOtp(null));
    }

    @Test
    void cAccountMustBeMobile() {
        assertDoesNotThrow(() -> ClientRegisterSupport.requireCPhoneAccount("13800138000"));
        CommonException ex = assertThrows(CommonException.class,
                () -> ClientRegisterSupport.requireCPhoneAccount("user01"));
        assertEquals("请使用手机号注册", ex.getMessage());
        assertThrows(CommonException.class, () -> ClientRegisterSupport.requireCPhoneAccount(""));
    }

    @Test
    void smsOtpFieldsRequired() {
        assertDoesNotThrow(() -> ClientRegisterSupport.requireSmsOtp("123456", "req-1"));
        CommonException ex = assertThrows(CommonException.class,
                () -> ClientRegisterSupport.requireSmsOtp("123456", " "));
        assertEquals("请先获取并填写短信验证码", ex.getMessage());
        assertThrows(CommonException.class, () -> ClientRegisterSupport.requireSmsOtp(null, "req-1"));
    }
}
