/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.sso.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.ql.auth.core.enums.SaClientTypeEnum;
import vip.ql.auth.modular.sso.param.AuthGetSsoAuthUrlParam;
import vip.ql.auth.modular.sso.param.AuthSsoClientCallbackParam;
import vip.ql.auth.modular.sso.param.AuthSsoTicketLoginParam;
import vip.ql.auth.modular.sso.service.AuthSsoService;
import vip.ql.common.pojo.CommonResult;

import jakarta.validation.Valid;

/**
 * 单点登录控制器
 *
 * @author xuyuxiang
 **/
@Tag(name = "单点登录控制器")
@RestController
@Validated
public class AuthSsoController {

    @Resource
    private AuthSsoService authSsoService;

    /**
     * B端获取认证中心地址
     *
     * @author xuyuxiang
     * @date 2026/8/8 12:18
     **/
    @Operation(summary = "B端获取认证中心地址")
    @GetMapping("/auth/sso/b/getSsoAuthUrl")
    public CommonResult<String> getSsoAuthUrl(@Valid AuthGetSsoAuthUrlParam authGetSsoAuthUrlParam) {
        return CommonResult.data(authSsoService.getSsoAuthUrl(authGetSsoAuthUrlParam, SaClientTypeEnum.B.getValue()));
    }

    /**
     * B端根据ticket执行单点登录
     *
     * @author xuyuxiang
     * @date 2026/6/5 15:15
     **/
    @Operation(summary = "B端根据ticket执行单点登录")
    @PostMapping("/auth/sso/b/doLoginByTicket")
    public CommonResult<String> doLoginByTicket(@RequestBody @Valid AuthSsoTicketLoginParam authSsoTicketLoginParam) {
        return CommonResult.data(authSsoService.doLoginByTicket(authSsoTicketLoginParam, SaClientTypeEnum.B.getValue()));
    }

    /**
     * B端单点注销回调
     *
     * @author xuyuxiang
     * @date 2026/6/25 10:36
     **/
    @Operation(summary = "B端单点注销回调")
    @RequestMapping("/auth/sso/b/logoutCall")
    public Object logoutCall(@Valid AuthSsoClientCallbackParam authSsoClientCallbackParam) {
        return authSsoService.logoutCall(SaClientTypeEnum.B.getValue());
    }

    /**
     * B端推送客户端地址
     *
     * @author xuyuxiang
     * @date 2026/6/15 10:00
     **/
    @Operation(summary = "推送客户端地址")
    @RequestMapping("/auth/sso/b/pushClient")
    public Object pushClient(@Valid AuthSsoClientCallbackParam authSsoClientCallbackParam) {
        return authSsoService.pushClient(SaClientTypeEnum.B.getValue());
    }
}
