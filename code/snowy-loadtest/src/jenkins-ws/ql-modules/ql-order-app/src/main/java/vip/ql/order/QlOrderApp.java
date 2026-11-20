/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.order;

import org.springframework.scheduling.annotation.EnableScheduling;

import com.github.xiaoymin.knife4j.spring.configuration.Knife4jAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.runner.AppStartupListener;
import vip.ql.order.modular.miaoda.MiaodaProperties;

/**
 * 订单服务 SpringBoot 启动类。
 * <p>
 * Feign 只扫描出站客户端包，不扫描 {@code vip.ql.order.feign}，避免本进程注册指向自身的 OrderFeign。
 *
 * @author xuyuxiang
 */
@Slf4j
@RestController
@EnableDiscoveryClient
@EnableConfigurationProperties(MiaodaProperties.class)
@EnableFeignClients(basePackages = {
        "vip.ql.auth.feign",
        "vip.ql.member.feign",
        "vip.ql.pay.feign",
        "vip.ql.client.feign",
        "vip.ql.investment.feign",
        "vip.ql.signin.feign",
        "vip.ql.sys.feign",
        "vip.ql.dev.feign",
        "vip.ql.biz.feign",
        "vip.ql.advertise.feign"
})
/* 全集群定时任务（资金池日汇总/驾驶舱快照/订单对账/支付补偿等）依赖调度，统一开启 */
@EnableScheduling
@SpringBootApplication(scanBasePackages = {"vip.ql"}, exclude = {
        Knife4jAutoConfiguration.class,
        RabbitAutoConfiguration.class
}, excludeName = {
        "org.dromara.oa.core.config.OaMainConfig"
})
public class QlOrderApp {

    // 关闭 druid 的 ping 探活，避免日志刷 discard long time none received connection
    static {
        System.setProperty("druid.mysql.usePingMethod", "false");
    }

    /**
     * 主启动函数
     *
     * @author xuyuxiang
     * @date 2026/7/8 14:22
     */
    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(QlOrderApp.class);
        springApplication.run(args);
        log.info(">>> {}", QlOrderApp.class.getSimpleName().toUpperCase() + " STARTING SUCCESS");
    }

    /**
     * 根路径探活
     *
     * @author xuyuxiang
     * @date 2026/6/18 11:15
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
