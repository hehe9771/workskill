/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.provider;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Service;
import vip.ql.auth.api.AuthInnerApi;
import vip.ql.auth.core.enums.SaClientTypeEnum;
import vip.ql.auth.modular.login.param.AuthAccountPasswordLoginParam;
import vip.ql.auth.modular.login.service.AuthService;
import vip.ql.common.pojo.CommonResult;

import jakarta.annotation.Resource;


/**
 * AuthInnerProvider
 *
 * @author dongxiayu
 */
@Service
public class AuthInnerProvider implements AuthInnerApi {

    @Resource
    private AuthService authService;

    /**
     * B端账号密码内部环境登录
     *
     * @param username
     * @param password
     * @author dongxiayu
     * @date 2026/6/1 18:30
     */
    @Override
    public CommonResult<String> doLogin(String username, String password) {
        AuthAccountPasswordLoginParam authAccountPasswordLoginParam = new AuthAccountPasswordLoginParam();
        authAccountPasswordLoginParam.setAccount(username);
        authAccountPasswordLoginParam.setPassword(password);
        return CommonResult.data(authService.doLogin(authAccountPasswordLoginParam, SaClientTypeEnum.B.getValue()));
    }

    /**
     * B端账号密码内部环境使用token登出
     *
     * @param token
     * @author dongxiayu
     * @date 2026/8/28 14:42
     */
    @Override
    public CommonResult<String> doLogout(String token) {
        if(StrUtil.isNotBlank(token)){
            StpUtil.logoutByTokenValue(token);
        }
        return CommonResult.ok();
    }

}
