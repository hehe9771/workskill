/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.pay.api.PayClientMethodApi;

/**
 * C端支付方式开关 Feign：order-app 经本接口访问 ql-pay-app。
 *
 * @author lyq
 */
@FeignClient(name = FeignConstant.PAY_APP, contextId = "PayClientMethodFeign", primary = false)
public interface PayClientMethodFeign extends PayClientMethodApi {

    @Override
    @PostMapping("/feign/pay/clientMethod/validate")
    void validate(@RequestParam(value = "scene", required = false) String scene,
                  @RequestParam(value = "payMethod", required = false) String payMethod);

    @Override
    @PostMapping("/feign/pay/clientMethod/validateCombined")
    void validateCombined(@RequestParam(value = "scene", required = false) String scene,
                          @RequestParam(value = "payMethod", required = false) String payMethod,
                          @RequestParam(value = "useBalance", required = false) boolean useBalance);
}
