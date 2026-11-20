/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member;

import com.github.xiaoymin.knife4j.spring.configuration.Knife4jAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.api.context.ClientLoginUserApiContextBean;
import vip.ql.common.runner.AppStartupListener;
import vip.ql.shopconfig.modular.trade.controller.ShopConfigTradeController;
import vip.ql.shopconfig.modular.trade.controller.ShopConfigTradeScheduledFeignController;
import vip.ql.shopconfig.modular.trade.service.impl.ShopConfigTradeScheduledServiceImpl;

@Slf4j
@RestController
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {
        "vip.ql.auth.feign",
        "vip.ql.order.feign",
        "vip.ql.sys.feign",
        "vip.ql.dev.feign",
        "vip.ql.biz.feign",
        "vip.ql.finance.feign",
        "vip.ql.ten.feign",
        "vip.ql.actionlog.feign",
        "vip.ql.signin.feign"
        /* spec 2.1 未列 finance.feign，但 3.3 要求会员转账走财务 Feign，必须扫 */
        /* 不扫 vip.ql.member.feign / vip.ql.client.feign：本进程提供 provider */
})
/* 涛思 outbox 推送依赖 @Scheduled（TdengineOutboxScheduler），必须开启调度 */
@EnableScheduling
@SpringBootApplication(exclude = {
        Knife4jAutoConfiguration.class,
        RabbitAutoConfiguration.class
}, excludeName = {
        "org.dromara.oa.core.config.OaMainConfig",
        "org.dromara.oa.core.config.OaSupplierConfig"
})
@ComponentScan(basePackages = "vip.ql", excludeFilters = {
        // 本进程提供 ClientLoginUserApiProvider，不能再扫入 Feign 版 clientLoginUserApi
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
                ClientLoginUserApiContextBean.class,
                // shopconfig-func 交易定时依赖 finance/investment-func，会员进程不带
                ShopConfigTradeScheduledServiceImpl.class,
                ShopConfigTradeController.class,
                ShopConfigTradeScheduledFeignController.class
        })
})
public class QlMemberApp {

    static {
        System.setProperty("druid.mysql.usePingMethod", "false");
    }

    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(QlMemberApp.class);
        springApplication.run(args);
        log.info(">>> {}", QlMemberApp.class.getSimpleName().toUpperCase() + " STARTING SUCCESS");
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
