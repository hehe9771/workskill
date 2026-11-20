/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.common.pojo.CommonResult;
import vip.ql.pay.modular.clientmethod.result.PayClientMethodsResult;
import vip.ql.pay.modular.clientmethod.service.PayClientMethodSwitchService;

/**
 * C端可用支付方式控制器。
 *
 * @author lyq
 */
@Tag(name = "C端可用支付方式")
@RestController
@Validated
public class PayClientMethodsClientController {

    @Resource
    private PayClientMethodSwitchService payClientMethodSwitchService;

    @Operation(summary = "获取当前场景可用支付方式")
    @SaClientCheckLogin
    @GetMapping("/pay/client/methods")
    public CommonResult<PayClientMethodsResult> methods(@RequestParam String scene,
                                                        @RequestParam(required = false) BigDecimal amount) {
        return CommonResult.data(payClientMethodSwitchService.listForClient(scene, amount));
    }
}
