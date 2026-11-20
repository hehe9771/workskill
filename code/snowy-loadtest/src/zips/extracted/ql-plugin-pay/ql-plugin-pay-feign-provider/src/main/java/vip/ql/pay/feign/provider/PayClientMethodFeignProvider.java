/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.pay.api.PayClientMethodApi;
import vip.ql.pay.feign.PayClientMethodFeign;

/**
 * C端支付方式开关 Feign 服务端（部署于 ql-pay-app）。
 *
 * @author lyq
 */
@RestController
public class PayClientMethodFeignProvider implements PayClientMethodFeign {

    /** 必须按名称注入本地 Provider，避免拿到 Feign 代理自调用。 */
    @Resource(name = "payClientMethodApiProvider")
    private PayClientMethodApi payClientMethodApi;

    @Override
    public void validate(String scene, String payMethod) {
        payClientMethodApi.validate(scene, payMethod);
    }

    @Override
    public void validateCombined(String scene, String payMethod, boolean useBalance) {
        payClientMethodApi.validateCombined(scene, payMethod, useBalance);
    }
}
