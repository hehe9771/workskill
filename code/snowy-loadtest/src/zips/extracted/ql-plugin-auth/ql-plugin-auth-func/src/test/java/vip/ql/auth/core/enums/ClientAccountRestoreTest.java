package vip.ql.auth.core.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientAccountRestoreTest {

    @Test
    void phoneOrWeixinLoginRestoresCancelledAccount() {
        assertTrue(ClientAccountRestore.onVerifiedLogin("CANCELLED", "PHONE"));
        assertTrue(ClientAccountRestore.onVerifiedLogin("CANCELLED", "WX_MINI"));
    }

    @Test
    void passwordLoginAndAdminDisableStayBlocked() {
        assertFalse(ClientAccountRestore.onVerifiedLogin("CANCELLED", "PASSWORD"));
        assertFalse(ClientAccountRestore.onVerifiedLogin("DISABLED", "PHONE"));
        assertFalse(ClientAccountRestore.onVerifiedLogin("ENABLE", "PHONE"));
    }
}
