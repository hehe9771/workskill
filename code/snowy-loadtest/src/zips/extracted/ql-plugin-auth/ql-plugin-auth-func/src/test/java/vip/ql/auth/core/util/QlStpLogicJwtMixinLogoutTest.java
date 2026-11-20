package vip.ql.auth.core.util;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.context.mock.SaTokenContextMockUtil;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoDefaultImpl;
import cn.dev33.satoken.jwt.SaJwtUtil;
import cn.dev33.satoken.stp.StpLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class QlStpLogicJwtMixinLogoutTest {

    private static final String SECRET = "ql-sa-jwt-mixin-test-secret-key-32b";

    @Test
    void logoutRejectsTheSameJwt() {
        SaTokenDao dao = new SaTokenDaoDefaultImpl();
        SaManager.setSaTokenDao(dao);
        SaTokenConfig config = new SaTokenConfig();
        config.setJwtSecretKey(SECRET);
        config.setTimeout(3600);
        StpLogic logic = SaJwtStpLogicFactory.mixin("C", config);
        String token = SaJwtUtil.createToken("C", 1001L, "PC", 3600, null, SECRET);

        assertEquals("1001", logic.getLoginIdNotHandle(token));
        logic.logoutByTokenValue(token);
        assertNull(logic.getLoginIdNotHandle(token));
    }

    @Test
    void logoutBlacklistsTheCurrentJwt() {
        SaTokenDao dao = new SaTokenDaoDefaultImpl();
        SaManager.setSaTokenDao(dao);
        SaTokenConfig config = new SaTokenConfig();
        config.setJwtSecretKey(SECRET);
        config.setTimeout(3600);
        config.setIsReadCookie(false);
        StpLogic logic = SaJwtStpLogicFactory.mixin("B", config);
        String token = SaJwtUtil.createToken("B", 1001L, "PC", 3600, null, SECRET);

        assertEquals("1001", logic.getLoginIdNotHandle(token));
        SaTokenContextMockUtil.setMockContext(() -> {
            logic.setTokenValueToStorage(token);
            logic.logout();
        });
        assertNull(logic.getLoginIdNotHandle(token));
    }

    @Test
    void missingLastActiveDoesNotFreezeJwt() {
        SaTokenDao dao = new SaTokenDaoDefaultImpl();
        SaManager.setSaTokenDao(dao);
        SaTokenConfig config = new SaTokenConfig();
        config.setJwtSecretKey(SECRET);
        config.setTimeout(3600);
        config.setActiveTimeout(1800);
        config.setIsReadCookie(false);
        StpLogic logic = SaJwtStpLogicFactory.mixin("C", config);
        String token = SaJwtUtil.createToken("C", 1001L, "MINI", 3600, null, SECRET);

        SaTokenContextMockUtil.setMockContext(() -> {
            logic.setTokenValueToStorage(token);
            assertEquals("1001", logic.getLoginId());
        });
    }
}
