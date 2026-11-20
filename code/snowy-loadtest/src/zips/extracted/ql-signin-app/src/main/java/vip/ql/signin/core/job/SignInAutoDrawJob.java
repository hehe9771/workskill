/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.core.job;

import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.signin.modular.userdraw.service.SignInAutoDrawService;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 每分钟按上海时区触发到期自动抽。
 */
@Component
public class SignInAutoDrawJob {

    @Resource
    private SignInAutoDrawService signInAutoDrawService;

    @Scheduled(cron = "0 * * * * ?", zone = "Asia/Shanghai")
    public void tick() {
        signInAutoDrawService.runDue(LocalDateTime.now(ZoneId.of("Asia/Shanghai")));
    }
}
