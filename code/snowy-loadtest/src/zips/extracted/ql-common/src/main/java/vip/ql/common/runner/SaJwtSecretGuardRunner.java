package vip.ql.common.runner;

import cn.hutool.extra.spring.SpringUtil;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 扫描到 vip.ql.common 的应用在启动时校验 JWT 密钥。
 */
@Component
public class SaJwtSecretGuardRunner implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        SaJwtSecretGuard.require(SpringUtil.getApplicationContext().getEnvironment());
    }
}
