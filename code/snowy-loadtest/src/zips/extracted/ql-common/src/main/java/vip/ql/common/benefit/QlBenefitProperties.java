/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.benefit;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 权益引擎配置（biz-app / web-app 共享，Nacos 中 ql.benefit 前缀）。
 * <p>{@code legacy-fallback=false} 时，无 PRODUCT/ROLE_OPEN 绑定则不再走旧 grantPackageRole /
 * issueOnPaySuccess 模板路径 / autoGrantBenefit。</p>
 *
 * @author lyq
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ql.benefit")
public class QlBenefitProperties {

    /**
     * 兼容期：无引擎绑定时是否回落旧发放逻辑。默认 true；预发/生产切引擎后可设为 false。
     */
    private boolean legacyFallback = true;
}
