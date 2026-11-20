/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web;

import org.springframework.scheduling.annotation.EnableScheduling;

import com.github.xiaoymin.knife4j.spring.configuration.Knife4jAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.runner.AppStartupListener;

/**
 * 主应用启动类（ql-web-app，默认端口 9101）。
 * 扫描 vip.ql / vip.xiaonuo，注册到 Nacos，并开启 Feign。
 * Knife4j 自动配置已排除，改由 Knife4jConfigure 做 springdoc 兼容。
 *
 * @author xuyuxiang
 */
@Slf4j
@RestController
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"vip.ql", "vip.xiaonuo"})
/* 全集群定时任务（资金池日汇总/驾驶舱快照/订单对账/支付补偿等）依赖调度，统一开启 */
@EnableScheduling
@SpringBootApplication(scanBasePackages = {"vip.ql", "vip.xiaonuo"}, exclude = {Knife4jAutoConfiguration.class})
public class QlWebApp {

    // 关闭 druid 的 ping 探活，避免日志刷 "discard long time none received connection"
    static {
        System.setProperty("druid.mysql.usePingMethod","false");
    }

    /**
     * 主启动函数
     *
     * @author xuyuxiang
     * @date 2026/6/18 18:06
     */
    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(QlWebApp.class);
        springApplication.run(args);
        log.info(">>> {}", QlWebApp.class.getSimpleName().toUpperCase() + " STARTING SUCCESS");
    }

    /**
     * 根路径探活，网关或运维探测时返回 WELCOME
     *
     * @author xuyuxiang
     * @date 2026/7/2 16:51
     **/
    @GetMapping("/")
    public String index() {
        return "WELCOME";
    }

    /**
     * 启动完成后打印应用信息
     */
    @Bean
    public AppStartupListener appStartupListener(){
        return new AppStartupListener();
    }
}
