package vip.ql.auth.modular.login.listener;

import cn.dev33.satoken.listener.SaTokenListenerForSimple;
import cn.hutool.crypto.digest.DigestUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "ql.app-push.enabled", havingValue = "true")
public class PushLogoutListener extends SaTokenListenerForSimple {
    private final JdbcTemplate jdbc;

    @Override
    public void doLogout(String type, Object loginId, String token) {
        if ("C".equals(type) && token != null)
            jdbc.update(
                    "UPDATE app_push_device SET active=0 WHERE user_id=? AND session_hash=?",
                    String.valueOf(loginId),
                    DigestUtil.sha256Hex(token));
    }

    @Override
    public void doKickout(String type, Object loginId, String token) {
        doLogout(type, loginId, token);
    }

    @Override
    public void doReplaced(String type, Object loginId, String token) {
        doLogout(type, loginId, token);
    }
}
