package vip.ql.client;

import cn.hutool.json.JSONObject;
import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BoundPhoneGuardTest {

    @Test
    void blankPhone_rejected() {
        ClientUserApi api = mock(ClientUserApi.class);
        when(api.getUserByIdWithoutException("8")).thenReturn(new JSONObject().set("phone", " "));
        CommonException ex = assertThrows(CommonException.class, () -> BoundPhoneGuard.require(api, 8L));
        assertEquals(BoundPhoneGuard.MESSAGE, ex.getMessage());
    }

    @Test
    void boundPhone_passes() {
        ClientUserApi api = mock(ClientUserApi.class);
        when(api.getUserByIdWithoutException("8")).thenReturn(new JSONObject().set("phone", "13800138000"));
        assertDoesNotThrow(() -> BoundPhoneGuard.require(api, 8L));
    }

    @Test
    void accountMobileWithoutPhoneColumn_passes() {
        ClientUserApi api = mock(ClientUserApi.class);
        when(api.getUserByIdWithoutException("8")).thenReturn(new JSONObject().set("account", "13800138000"));
        assertDoesNotThrow(() -> BoundPhoneGuard.require(api, 8L));
    }

    @Test
    void missingApi_skips() {
        assertDoesNotThrow(() -> BoundPhoneGuard.require(null, 8L));
    }
}
