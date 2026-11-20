package vip.ql.client.core.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientPasswordUtlTest {

    @Test
    void builtinWeakPasswordListIsEmptyWhenDevBeanMissing() {
        assertTrue(ClientPasswordUtl.builtinWeakPasswordList().isEmpty());
    }
}
