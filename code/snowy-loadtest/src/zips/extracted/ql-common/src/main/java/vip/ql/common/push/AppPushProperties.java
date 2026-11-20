package vip.ql.common.push;

import lombok.Data;

import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ql.app-push")
public class AppPushProperties {
    private boolean enabled = false;
    private boolean workerEnabled = false;
    private String appId = "__UNI__F1BB014";
    private String environment = "test";
    private String bridgeUrl;
    private String bridgeSecret;
    private java.util.Set<String> disabledEvents = new java.util.HashSet<>();
}
