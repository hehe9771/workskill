/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin;

import com.github.xiaoymin.knife4j.spring.configuration.Knife4jAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.runner.AppStartupListener;

/**
 * 签到红包服务 SpringBoot 启动类。
 * <p>
 * Feign 只扫描出站客户端包，不扫描 {@code vip.ql.signin.feign}，避免本进程注册指向自身的 SignInFeign；
 * 另扫描 {@code vip.ql.signin.modular.packagesign.support.feign}（会员/财务支撑 → biz）。
 * <p>
 * 组件扫描刻意收窄：避免其它 {@code *-api} 中残留的 {@code @Component}/{@code @Service}
 *（如 member-api 的 MemberUserIdResolveSupport）在本进程被误注册。
 *
 * @author lyq
 */
@Slf4j
@RestController
@EnableScheduling
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {
        "vip.ql.auth.feign",
        "vip.ql.client.feign",
        "vip.ql.order.feign",
        "vip.ql.sys.feign",
        "vip.ql.dev.feign",
        "vip.ql.signin.modular.packagesign.support.feign"
})
@SpringBootApplication(scanBasePackages = {
        "vip.ql.signin",
        "vip.ql.common",
        "vip.ql.auth",
        "vip.ql.order.api",
        "vip.ql.sys",
        "vip.ql.dev",
        "vip.ql.dbs"
}, exclude = {
        Knife4jAutoConfiguration.class,
        RabbitAutoConfiguration.class
}, excludeName = {
        "org.dromara.oa.core.config.OaMainConfig"
})
public class QlSignInApp {

    // 关闭 druid 的 ping 探活，避免日志刷 discard long time none received connection
    static {
        System.setProperty("druid.mysql.usePingMethod", "false");
    }

    /**
     * 主启动函数
     *
     * @author lyq
     * @date 2026/7/4 10:12
     */
    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(QlSignInApp.class);
        springApplication.run(args);
        log.info(">>> {}", QlSignInApp.class.getSimpleName().toUpperCase() + " STARTING SUCCESS");
    }

    /**
     * 根路径探活
     *
     * @author lyq
     * @date 2026/8/11 16:45
     */
    @GetMapping("/")
    public String index() {
        return "WELCOME";
    }

    /**
     * 启动完成后打印应用信息
     */
    @Bean
    public AppStartupListener appStartupListener() {
        return new AppStartupListener();
    }
}
