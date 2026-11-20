/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.provider;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import vip.ql.pay.api.PayClientMethodApi;
import vip.ql.pay.modular.clientmethod.service.PayClientMethodSwitchService;

/**
 * 本进程 C端支付方式开关 API 实现。
 *
 * @author lyq
 */
@Service
@Primary
public class PayClientMethodApiProvider implements PayClientMethodApi {

    @Resource
    private PayClientMethodSwitchService payClientMethodSwitchService;

    @Override
    public void validate(String scene, String payMethod) {
        payClientMethodSwitchService.validate(scene, payMethod);
    }

    @Override
    public void validateCombined(String scene, String payMethod, boolean useBalance) {
        payClientMethodSwitchService.validateCombined(scene, payMethod, useBalance);
    }
}
