/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.ali.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.pay.modular.ali.param.PayAliCodePayParam;
import vip.ql.pay.modular.ali.param.PayAliPcParam;
import vip.ql.pay.modular.ali.param.PayAliQrParam;
import vip.ql.pay.modular.ali.param.PayAliWapParam;
import vip.ql.pay.modular.ali.service.PayAliService;

import jakarta.validation.Valid;

/**
 * 支付宝控制器
 *
 * @author xuyuxiang
 **/
@Tag(name = "支付宝控制器")
@RestController
@Validated
public class PayAliController {

    @Resource
    private PayAliService payAliService;

    /**
     * 支付回调通知
     *
     * @author xuyuxiang
     * @date 2026/8/20 13:30
     */
    @Operation(summary = "支付回调通知")
    @PostMapping("/pay/ali/notifyUrl")
    public String notifyUrl(HttpServletRequest request) {
        return payAliService.notifyUrl(request);
    }

    /**
     * 商家账户余额查询
     *
     * @author xuyuxiang
     * @date 2026/6/11 15:48
     */
    @Operation(summary = "商家账户余额查询")
    @GetMapping("/pay/ali/accountQuery")
    public CommonResult<String> accountQuery() {
        return CommonResult.data(payAliService.accountQuery());
    }

    /**
     * 支付宝付款码支付
     *
     * @author xuyuxiang
     * @date 2026/8/27 9:15
     */
    @Operation(summary = "支付宝付款码支付")
    @GetMapping("/pay/ali/codePay")
    public CommonResult<String> codePay(@Valid PayAliCodePayParam payAliCodePayParam) {
        payAliService.codePay(payAliCodePayParam);
        return CommonResult.ok();
    }

    /**
     * 支付宝扫码支付，返回二维码base64
     *
     * @author xuyuxiang
     * @date 2026/8/4 16:45
     */
    @Operation(summary = "支付宝扫码支付")
    @GetMapping("/pay/ali/qrPay")
    public CommonResult<String> qrPay(@Valid PayAliQrParam payAliQrParam) {
        return CommonResult.data(payAliService.qrPay(payAliQrParam));
    }

    /**
     * 支付宝PC支付，返回PC网页地址
     *
     * @author xuyuxiang
     * @date 2026/7/5 13:36
     */
    @Operation(summary = "支付宝PC支付")
    @GetMapping("/pay/ali/pcPay")
    public CommonResult<String> pcPay(@Valid PayAliPcParam payAliPcParam) {
        return CommonResult.data(payAliService.pcPay(payAliPcParam));
    }

    /**
     * 支付宝WAP支付，返回WAP网页地址
     *
     * @author xuyuxiang
     * @date 2026/8/13 9:00
     */
    @Operation(summary = "支付宝WAP支付")
    @GetMapping("/pay/ali/wapPay")
    public CommonResult<String> wapPay(PayAliWapParam payAliWapParam) {
        return CommonResult.data(payAliService.wapPay(payAliWapParam));
    }
}
