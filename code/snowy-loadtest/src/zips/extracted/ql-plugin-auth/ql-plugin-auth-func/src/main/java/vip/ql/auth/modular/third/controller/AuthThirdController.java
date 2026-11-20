/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.third.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import me.zhyd.oauth.model.AuthCallback;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.modular.third.entity.AuthThirdUser;
import vip.ql.auth.modular.third.param.AuthThirdBindAccountParam;
import vip.ql.auth.modular.third.param.AuthThirdCallbackParam;
import vip.ql.auth.modular.third.param.AuthThirdRenderParam;
import vip.ql.auth.modular.third.param.AuthThirdUserPageParam;
import vip.ql.auth.modular.third.result.AuthThirdRenderResult;
import vip.ql.auth.modular.third.service.AuthThirdService;
import vip.ql.common.pojo.CommonResult;

import jakarta.validation.Valid;

/**
 * 第三方登录控制器
 *
 * @author xuyuxiang
 **/
@Tag(name = "三方登录控制器")
@RestController
@Validated
public class AuthThirdController {

    @Resource
    private AuthThirdService authThirdService;

    /**
     * 第三方登录页面渲染
     *
     * @author xuyuxiang
     * @date 2026/6/23 13:24
     **/
    @Operation(summary = "第三方登录页面渲染")
    @GetMapping("/auth/third/render")
    public CommonResult<AuthThirdRenderResult> render(@Valid AuthThirdRenderParam authThirdRenderParam) {
        return CommonResult.data(authThirdService.render(authThirdRenderParam));
    }

    /**
     * 第三方登录授权回调
     *
     * @author xuyuxiang
     * @date 2026/7/21 9:24
     **/
    @Operation(summary = "第三方登录授权回调")
    @GetMapping("/auth/third/callback")
    public CommonResult<String> callback(@Valid AuthThirdCallbackParam authThirdCallbackParam, AuthCallback authCallback) {
        return CommonResult.data(authThirdService.callback(authThirdCallbackParam, authCallback));
    }

    /**
     * 第三方登录绑定账号
     *
     * @author xuyuxiang
     * @date 2026/6/9 9:21
     **/
    @Operation(summary = "第三方登录绑定账号")
    @PostMapping("/auth/third/bindAccount")
    public CommonResult<String> bindAccount(@RequestBody @Valid AuthThirdBindAccountParam authThirdBindAccountParam) {
        return CommonResult.data(authThirdService.bindAccount(authThirdBindAccountParam));
    }

    /**
     * 获取三方用户分页
     *
     * @author xuyuxiang
     * @date 2026/7/30 16:27
     */
    @Operation(summary = "获取三方用户分页")
    @GetMapping("/auth/third/page")
    public CommonResult<Page<AuthThirdUser>> page(AuthThirdUserPageParam authThirdUserPageParam) {
        return CommonResult.data(authThirdService.page(authThirdUserPageParam));
    }
}
