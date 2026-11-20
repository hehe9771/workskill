/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 支付插件配置
 *
 * @author lyq
 **/
@Getter
@Setter
@ConfigurationProperties(prefix = "ql.pay")
public class QlPayProperties {

    /** 是否开放 Snowy 演示下单接口，生产默认关闭 */
    private boolean sampleApiEnabled = false;
}
