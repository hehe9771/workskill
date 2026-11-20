/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay;

import org.springframework.scheduling.annotation.EnableScheduling;

import com.github.xiaoymin.knife4j.spring.configuration.Knife4jAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.runner.AppStartupListener;

@Slf4j
@RestController
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {
        "vip.ql.auth.feign",
        "vip.ql.order.feign",
        "vip.ql.sys.feign",
        "vip.ql.dev.feign",
        "vip.ql.biz.feign",
        "vip.ql.investment.feign",
        "vip.ql.ten.feign"
})
/* 全集群定时任务（资金池日汇总/驾驶舱快照/订单对账/支付补偿等）依赖调度，统一开启 */
@EnableScheduling
@SpringBootApplication(scanBasePackages = {"vip.ql"}, exclude = {
        Knife4jAutoConfiguration.class,
        RabbitAutoConfiguration.class
}, excludeName = {
        "org.dromara.oa.core.config.OaMainConfig",
        "org.dromara.oa.core.config.OaSupplierConfig"
})
public class QlPayApp {

    static {
        System.setProperty("druid.mysql.usePingMethod", "false");
    }

    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(QlPayApp.class);
        springApplication.run(args);
        log.info(">>> {}", QlPayApp.class.getSimpleName().toUpperCase() + " STARTING SUCCESS");
    }

    @GetMapping("/")
    public String index() {
        return "WELCOME";
    }

    @Bean
    public AppStartupListener appStartupListener() {
        return new AppStartupListener();
    }
}

