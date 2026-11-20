/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.client.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.degrade.HotspotAdmission;
import vip.ql.common.degrade.QlDegradeProperties;
import vip.ql.common.degrade.UserActionRateLimiter;
import vip.ql.common.pojo.CommonResult;
import vip.ql.signin.api.SignInApi;
import vip.ql.signin.api.param.SignInAccountParam;
import vip.ql.signin.api.param.SignInChancePageParam;
import vip.ql.signin.api.result.SignInChanceDetailResult;
import vip.ql.signin.api.result.SignInChanceItemResult;
import vip.ql.signin.api.result.SignInChanceSummaryResult;
import vip.ql.signin.api.result.SignInOneClickResult;
import vip.ql.signin.api.result.SignInResult;

/**
 * C 端签到红包控制器（部署于 ql-signin-app；URL 保持 /order/client/signIn/** 兼容 H5）。
 *
 * @author lyq
 */
@Tag(name = "C端签到红包")
@RestController
@Validated
public class SignInClientController {

    @Resource(name = "signInApiProvider")
    private SignInApi signInApi;

    @Resource
    private HotspotAdmission hotspotAdmission;

    @Resource
    private QlDegradeProperties degradeProperties;

    @Resource
    private UserActionRateLimiter userActionRateLimiter;

    @Operation(summary = "签到")
    @SaClientCheckLogin
    @PostMapping("/order/client/signIn")
    public CommonResult<SignInResult> signIn(@RequestParam(value = "account", required = false) String account,
                                             @RequestBody(required = false) SignInAccountParam body) {
        String dest = StrUtil.blankToDefault(account, body == null ? null : body.getAccount());
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        userActionRateLimiter.checkSignIn(String.valueOf(userId));
        return CommonResult.data(hotspotAdmission.call(HotspotAdmission.SIGN_IN, degradeProperties.getSignInMaxConcurrent(),
                () -> signInApi.signIn(userId, dest)));
    }

    @Operation(summary = "一键签到")
    @SaClientCheckLogin
    @PostMapping("/order/client/signIn/oneClick")
    public CommonResult<SignInOneClickResult> oneClick(
            @RequestParam(value = "account", required = false) String account,
            @RequestBody(required = false) SignInAccountParam body) {
        String dest = StrUtil.blankToDefault(account, body == null ? null : body.getAccount());
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        userActionRateLimiter.checkSignIn(String.valueOf(userId));
        return CommonResult.data(hotspotAdmission.call(HotspotAdmission.SIGN_IN, degradeProperties.getSignInMaxConcurrent(),
                () -> signInApi.oneClick(userId, dest)));
    }

    @Operation(summary = "签到机会汇总")
    @SaClientCheckLogin
    @GetMapping("/order/client/signIn/summary")
    public CommonResult<SignInChanceSummaryResult> summary() {
        return CommonResult.data(signInApi.summaryChance(Long.valueOf(StpClientUtil.getLoginIdAsString())));
    }

    @Operation(summary = "签到机会分页")
    @SaClientCheckLogin
    @GetMapping("/order/client/signIn/page")
    public CommonResult<Page<SignInChanceItemResult>> page(SignInChancePageParam param) {
        return CommonResult.data(signInApi.pageChance(Long.valueOf(StpClientUtil.getLoginIdAsString()), param));
    }

    @Operation(summary = "签到机会详情")
    @SaClientCheckLogin
    @GetMapping("/order/client/signIn/detail")
    public CommonResult<SignInChanceDetailResult> detail(@RequestParam Long id) {
        return CommonResult.data(signInApi.detailChance(Long.valueOf(StpClientUtil.getLoginIdAsString()), id));
    }
}
