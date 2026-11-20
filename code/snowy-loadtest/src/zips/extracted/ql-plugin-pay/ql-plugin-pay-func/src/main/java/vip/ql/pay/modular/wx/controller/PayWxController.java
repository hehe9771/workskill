/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.wx.controller;

import cn.hutool.json.JSONObject;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.pojo.CommonResult;
import vip.ql.pay.modular.wx.param.PayWxCodePayParam;
import vip.ql.pay.modular.wx.param.PayWxH5Param;
import vip.ql.pay.modular.wx.param.PayWxJsParam;
import vip.ql.pay.modular.wx.param.PayWxQrParam;
import vip.ql.pay.modular.wx.service.PayWxService;

import jakarta.validation.Valid;
import java.io.IOException;

/**
 * 微信控制器
 *
 * @author xuyuxiang
 **/
@Tag(name = "微信控制器")
@RestController
@Validated
public class PayWxController {

    @Resource
    private PayWxService payWxService;

    /**
     * 支付回调通知
     *
     * @author xuyuxiang
     * @date 2026/8/23 18:36
     */
    @Operation(summary = "支付回调通知")
    @PostMapping("/pay/wx/notifyUrl")
    public String notifyUrl(@RequestBody String notifyData) {
        return payWxService.notifyUrl(notifyData);
    }

    /**
     * 退款回调通知
     *
     * @author xuyuxiang
     * @date 2026/6/15 10:54
     */
    @Operation(summary = "退款回调通知")
    @PostMapping("/pay/wx/refundNotifyUrl")
    public String refundNotifyUrl(@RequestBody String notifyData) {
        return payWxService.refundNotifyUrl(notifyData);
    }

    /**
     * 获取授权地址
     *
     * @author xuyuxiang
     * @date 2026/6/7 16:24
     */
    @Operation(summary = "获取授权地址")
    @GetMapping("/pay/wx/authUrl")
    public CommonResult<String> authUrl() {
        return CommonResult.data(payWxService.authUrl());
    }

    /**
     * 授权回调通知
     *
     * @author xuyuxiang
     * @date 2026/6/26 13:36
     */
    @Operation(summary = "授权回调通知")
    @GetMapping("/pay/wx/authNotifyUrl")
    public void authNotifyUrl(String code) throws IOException {
        payWxService.authNotifyUrl(code);
    }

    /**
     * 商家账户余额查询
     *
     * @author xuyuxiang
     * @date 2026/8/24 17:00
     */
    @Operation(summary = "商家账户余额查询")
    @GetMapping("/pay/wx/accountQuery")
    public CommonResult<String> accountQuery() {
        return CommonResult.data(payWxService.accountQuery());
    }

    /**
     * 微信付款码支付
     *
     * @author xuyuxiang
     * @date 2026/6/16 12:21
     */
    @Operation(summary = "微信付款码支付")
    @GetMapping("/pay/wx/codePay")
    public CommonResult<String> codePay(@Valid PayWxCodePayParam payWxCodePayParam) {
        payWxService.codePay(payWxCodePayParam);
        return CommonResult.ok();
    }

    /**
     * 微信扫码支付，返回二维码base64
     *
     * @author xuyuxiang
     * @date 2026/6/11 12:18
     */
    @Operation(summary = "微信扫码支付")
    @GetMapping("/pay/wx/qrPay")
    public CommonResult<String> qrPay(@Valid PayWxQrParam payWxQrParam) {
        return CommonResult.data(payWxService.qrPay(payWxQrParam));
    }

    /**
     * 微信JSAPI支付，返回支付所需参数
     *
     * @author xuyuxiang
     * @date 2026/7/27 9:48
     */
    @Operation(summary = "微信JSAPI支付")
    @GetMapping("/pay/wx/jsPay")
    public CommonResult<JSONObject> jsPay(@Valid PayWxJsParam payWxJsParam) {
        return CommonResult.data(payWxService.jsPay(payWxJsParam));
    }

    /**
     * 微信H5支付，返回支付跳转链接
     *
     * @author xuyuxiang
     * @date 2026/7/2 10:54
     */
    @Operation(summary = "微信H5支付")
    @GetMapping("/pay/wx/h5Pay")
    public CommonResult<String> h5Pay(PayWxH5Param payWxH5Param) {
        return CommonResult.data(payWxService.h5Pay(payWxH5Param));
    }
}
