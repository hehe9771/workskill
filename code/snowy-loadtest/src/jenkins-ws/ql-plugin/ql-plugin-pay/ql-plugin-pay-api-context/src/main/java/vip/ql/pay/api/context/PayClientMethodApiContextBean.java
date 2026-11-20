/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.pay.api.PayClientMethodApi;
import vip.ql.pay.feign.PayClientMethodFeign;

/**
 * PayClientMethodApi 上下文：非 pay-app 进程内通过 Feign 访问 ql-pay-app。
 *
 * @author lyq
 */
@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "payClientMethodApiProvider")
public class PayClientMethodApiContextBean implements PayClientMethodApi {

    private final PayClientMethodFeign payClientMethodFeign;

    @Override
    public void validate(String scene, String payMethod) {
        payClientMethodFeign.validate(scene, payMethod);
    }

    @Override
    public void validateCombined(String scene, String payMethod, boolean useBalance) {
        payClientMethodFeign.validateCombined(scene, payMethod, useBalance);
    }
}
