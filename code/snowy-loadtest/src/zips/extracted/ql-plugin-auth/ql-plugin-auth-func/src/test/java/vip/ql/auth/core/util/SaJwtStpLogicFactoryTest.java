package vip.ql.auth.core.util;

import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.jwt.StpLogicJwtForMixin;
import cn.dev33.satoken.stp.StpLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaJwtStpLogicFactoryTest {

    private static StpLogic mixin() {
        SaTokenConfig config = new SaTokenConfig();
        config.setJwtSecretKey("ql-sa-jwt-mixin-test-secret-key-32b");
        return SaJwtStpLogicFactory.mixin("C", config);
    }

    @Test
    void mixinSupportsExtra() {
        StpLogic logic = mixin();
        assertInstanceOf(StpLogicJwtForMixin.class, logic);
        assertTrue(logic.isSupportExtra());
    }

    @Test
    void blankTokenDoesNotThrowJwtEmpty() {
        StpLogic logic = mixin();
        assertDoesNotThrow(() -> logic.getLoginIdNotHandle(""));
        assertDoesNotThrow(() -> logic.getLoginIdNotHandle("   "));
        assertNull(logic.getLoginIdNotHandle(""));
        assertNull(logic.getLoginIdNotHandle(null));
        assertDoesNotThrow(() -> logic.getExtra("", "loginChannel"));
        assertNull(logic.getExtra("", "loginChannel"));
    }
}
