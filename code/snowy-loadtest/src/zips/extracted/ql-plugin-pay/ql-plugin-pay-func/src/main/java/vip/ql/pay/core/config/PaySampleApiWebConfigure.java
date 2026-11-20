/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vip.ql.pay.core.interceptor.PaySampleApiInterceptor;

/**
 * 在支付插件内注册演示下单拦截器，不改各 app GlobalConfigure。
 *
 * @author lyq
 **/
@Configuration
@EnableConfigurationProperties(QlPayProperties.class)
public class PaySampleApiWebConfigure implements WebMvcConfigurer {

    private final QlPayProperties properties;

    public PaySampleApiWebConfigure(QlPayProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new PaySampleApiInterceptor(properties))
                .order(Ordered.HIGHEST_PRECEDENCE)
                .addPathPatterns("/pay/wx/**", "/pay/ali/**", "/pay/notify/**");
    }
}
