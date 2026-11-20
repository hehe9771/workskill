/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.common.pojo.CommonResult;

/**
 * AuthFeign
 *
 * @author dongxiayu
 */
@FeignClient(name= FeignConstant.WEB_APP, contextId = "AuthInnerFeign")
public interface AuthInnerFeign {

    /**
     * B端账号密码内部环境登录
     *
     * @author dongxiayu
     * @date 2026/6/3 11:48
     **/
    @PostMapping("/feign/auth/b/inner/doLogin")
    CommonResult<String> doLogin(@RequestParam("username") String username, @RequestParam("password") String password);

    /**
     * B端账号密码内部环境登出
     *
     * @author dongxiayu
     * @date 2026/8/6 14:36
     **/
    @PostMapping("/feign/auth/b/inner/doLogout")
    CommonResult<String> doLogout(@RequestParam("token") String token);

}
