/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.api.context;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.auth.api.AuthInnerApi;
import vip.ql.auth.feign.AuthInnerFeign;
import vip.ql.common.pojo.CommonResult;

/**
 *
 * AuthInnerApi上下文Bean
 *
 * @author dongxiayu
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class AuthInnerApiContextBean implements AuthInnerApi {

    private final AuthInnerFeign authInnerFeign;

    /**
     * B端账号密码内部环境登录
     *
     * @param username
     * @param password
     * @author dongxiayu
     * @date 2026/8/20 12:00
     */
    @Override
    public CommonResult<String> doLogin(String username, String password) {
        return this.authInnerFeign.doLogin(username, password);
    }

    /**
     * B端账号密码内部环境使用token登出
     *
     * @param token
     * @author dongxiayu
     * @date 2026/6/4 13:21
     */
    @Override
    public CommonResult<String> doLogout(String token) {
        return null;
    }
}
