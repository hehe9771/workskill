package vip.ql.common.id;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "ql.id")
public class QlIdProperties {
    /** 1–31，每个微服务唯一 */
    private long workerId = 1;
    /** 1–31，机房；单机房保持 1 */
    private long datacenterId = 1;
}
