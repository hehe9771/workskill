package vip.ql.common.runner;

import cn.hutool.core.util.StrUtil;
import org.springframework.core.env.Environment;

/**
 * 使用 sa-token 的进程必须显式配置 JWT 密钥，禁止回落到仓库里的默认值。
 */
public final class SaJwtSecretGuard {

    private SaJwtSecretGuard() {
    }

    public static void require(Environment environment) {
        if (environment == null || !environment.containsProperty("sa-token.token-name")) {
            return;
        }
        String secret = environment.getProperty("sa-token.jwt-secret-key", "");
        if (StrUtil.isBlank(secret)) {
            throw new IllegalStateException("QL_SA_JWT_SECRET 未配置");
        }
    }
}
