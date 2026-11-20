/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.prop;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 通用基础配置
 *
 * @author xuyuxiang
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ql.config.common")
public class CommonProperties {

    /**
     * 前端地址
     */
    private String frontUrl;

    /**
     * 后端地址
     */
    private String backendUrl;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 后端路由
     */
    private List<Map<String, String>> backendPaths;

}
