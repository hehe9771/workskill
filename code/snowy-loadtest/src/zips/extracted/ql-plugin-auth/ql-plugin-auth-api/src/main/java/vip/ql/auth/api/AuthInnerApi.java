/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.api;

import vip.ql.common.pojo.CommonResult;

/**
 * AuthInnerApi
 *
 * @author dongxiayu
 */
public interface AuthInnerApi {

    /**
     * B端账号密码内部环境登录
     *
     * @author dongxiayu
     * @date 2026/7/3 15:27
     **/
    CommonResult<String> doLogin(String username, String password);

    /**
     * B端账号密码内部环境使用token登出
     *
     * @author dongxiayu
     * @date 2026/6/4 9:45
     **/
    CommonResult<String> doLogout(String token);
}
