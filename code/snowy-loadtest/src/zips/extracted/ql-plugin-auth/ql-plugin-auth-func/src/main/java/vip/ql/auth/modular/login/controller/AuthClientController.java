/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.enums.SaClientTypeEnum;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.auth.modular.login.param.*;
import vip.ql.auth.modular.login.result.AuthPicValidCodeResult;
import vip.ql.auth.modular.login.result.AuthWxMiniLoginResult;
import vip.ql.auth.modular.login.service.AuthService;
import vip.ql.auth.modular.login.service.AuthWxMiniLoginService;
import vip.ql.common.pojo.CommonResult;

import jakarta.validation.Valid;

/**
 * C端登录控制器
 *
 * @author xuyuxiang
 */
@Tag(name = "C端登录控制器")
@RestController
@Validated
public class AuthClientController {

    @Resource
    private AuthService authService;

    @Resource
    private AuthWxMiniLoginService authWxMiniLoginService;

    /**
     * C端获取图片验证码
     *
     * @author xuyuxiang
     * @date 2026/8/5 14:54
     **/
    @Operation(summary = "C端获取图片验证码")
    @GetMapping("/auth/c/getPicCaptcha")
    public CommonResult<AuthPicValidCodeResult> getPicCaptcha() {
        return CommonResult.data(authService.getPicCaptcha(SaClientTypeEnum.C.getValue()));
    }

    /**
     * C端获取手机登录验证码
     *
     * @author xuyuxiang
     * @date 2026/6/8 17:51
     **/
    @Operation(summary = "C端获取手机登录验证码")
    @GetMapping("/auth/c/getPhoneValidCode")
    public CommonResult<String> getPhoneValidCode(@Valid AuthGetPhoneValidCodeParam authGetPhoneValidCodeParam) {
        return CommonResult.data(authService.getPhoneValidCode(authGetPhoneValidCodeParam, SaClientTypeEnum.C.getValue()));
    }

    /**
     * C端获取邮箱登录验证码
     *
     * @author xuyuxiang
     * @date 2026/8/23 15:15
     **/
    @Operation(summary = "C端获取邮箱登录验证码")
    @GetMapping("/auth/c/getEmailValidCode")
    public CommonResult<String> getEmailValidCode(@Valid AuthGetEmailValidCodeParam authGetEmailValidCodeParam) {
        return CommonResult.data(authService.getEmailValidCode(authGetEmailValidCodeParam, SaClientTypeEnum.C.getValue()));
    }

    /**
     * C端账号密码登录
     *
     * @author xuyuxiang
     * @date 2026/7/30 9:51
     **/
    @Operation(summary = "C端账号密码登录")
    @PostMapping("/auth/c/doLogin")
    public CommonResult<String> doLogin(@RequestBody @Valid AuthAccountPasswordLoginParam authAccountPasswordLoginParam) {
        return CommonResult.data(authService.doLogin(authAccountPasswordLoginParam, SaClientTypeEnum.C.getValue()));
    }

    /**
     * C端手机验证码登录
     *
     * @author xuyuxiang
     * @date 2026/8/15 16:06
     **/
    @Operation(summary = "C端手机验证码登录")
    @PostMapping("/auth/c/doLoginByPhone")
    public CommonResult<String> doLoginByPhone(@RequestBody @Valid AuthPhoneValidCodeLoginParam authPhoneValidCodeLoginParam) {
        return CommonResult.data(authService.doLoginByPhone(authPhoneValidCodeLoginParam, SaClientTypeEnum.C.getValue()));
    }

    /**
     * C端微信小程序登录
     **/
    @Operation(summary = "C端微信小程序登录")
    @PostMapping("/auth/c/doLoginByWxMini")
    public CommonResult<AuthWxMiniLoginResult> doLoginByWxMini(@RequestBody @Valid AuthWxMiniLoginParam authWxMiniLoginParam) {
        return CommonResult.data(authWxMiniLoginService.doLogin(authWxMiniLoginParam));
    }

    /**
     * C端邮箱验证码登录
     *
     * @author xuyuxiang
     * @date 2026/7/31 14:00
     **/
    @Operation(summary = "C端邮箱验证码登录")
    @PostMapping("/auth/c/doLoginByEmail")
    public CommonResult<String> doLoginByEmail(@RequestBody @Valid AuthEmailValidCodeLoginParam authEmailValidCodeLoginParam) {
        return CommonResult.data(authService.doLoginByEmail(authEmailValidCodeLoginParam, SaClientTypeEnum.C.getValue()));
    }

    /**
     * C端退出
     *
     * @author xuyuxiang
     * @date 2026/6/23 9:36
     **/
    @Operation(summary = "C端退出")
    @SaClientCheckLogin
    @GetMapping("/auth/c/doLogout")
    public CommonResult<String> doLogout() {
        StpClientUtil.logout();
        return CommonResult.ok();
    }

    /**
     * C端获取用户信息
     *
     * @author xuyuxiang
     * @date 2026/6/28 13:51
     **/
    @Operation(summary = "C端获取用户信息")
    @SaClientCheckLogin
    @GetMapping("/auth/c/getLoginUser")
    public CommonResult<SaBaseClientLoginUser> getLoginUser() {
        return CommonResult.data(authService.getClientLoginUser());
    }

    /**
     * C端注册
     *
     * @author xuyuxiang
     * @date 2026/6/8 16:36
     **/
    @Operation(summary = "C端注册")
    @PostMapping("/auth/c/register")
    public CommonResult<String> register(@RequestBody @Valid AuthRegisterParam authRegisterParam) {
        authService.register(authRegisterParam, SaClientTypeEnum.C.getValue());
        return CommonResult.ok();
    }

    /**
     * C端动态口令登录
     *
     * @author xuyuxiang
     * @date 2026/7/7 14:30
     **/
    @Operation(summary = "C端动态口令登录")
    @PostMapping("/auth/c/doLoginByOtp")
    public CommonResult<String> doLoginByOtp(@RequestBody @Valid AuthOtpLoginParam authOtpLoginParam) {
        return CommonResult.data(authService.doLoginByOtp(authOtpLoginParam, SaClientTypeEnum.C.getValue()));
    }

    /**
     * C端判断是否登录
     *
     * @author xuyuxiang
     * @date 2026/7/20 13:51
     **/
    @Operation(summary = "C端判断是否登录")
    @GetMapping("/auth/c/isLogin")
    public CommonResult<Boolean> isLogin() {
        return CommonResult.data(StpClientUtil.isLogin());
    }
}
