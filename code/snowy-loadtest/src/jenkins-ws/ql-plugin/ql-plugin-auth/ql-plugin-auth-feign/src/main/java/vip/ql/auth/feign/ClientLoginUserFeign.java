/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.auth.core.pojo.ClientLoginUser;
import vip.ql.auth.core.pojo.SysLoginUser;
import vip.ql.common.consts.FeignConstant;

import java.util.List;

/**
 * ClientLoginUserFeign
 *
 * @author dongxiayu
 */
@FeignClient(name= FeignConstant.WEB_APP, contextId = "ClientLoginUserFeign")
public interface ClientLoginUserFeign {

    /**
     * 根据id获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/6/4 10:00
     **/
    @PostMapping("/feign/client/login/user/getUserById")
    SysLoginUser getUserById(@RequestParam("id") String id);

    /**
     * 根据id获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/29 11:48
     **/
    @PostMapping("/feign/client/login/user/getClientUserById")
    ClientLoginUser getClientUserById(@RequestParam("id") String id);

    /**
     * 根据账号获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/2 12:21
     **/
    @PostMapping("/feign/client/login/user/getUserByAccount")
    SysLoginUser getUserByAccount(@RequestParam("account") String account);

    /**
     * 根据账号获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/2 11:51
     **/
    @PostMapping("/feign/client/login/user/getClientUserByAccount")
    ClientLoginUser getClientUserByAccount(@RequestParam("account") String account);

    /**
     * 根据手机号获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/22 17:42
     **/
    @PostMapping("/feign/client/login/user/getUserByPhone")
    SysLoginUser getUserByPhone(@RequestParam("phone") String phone);

    /**
     * 根据邮箱获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/6/7 14:48
     **/
    @PostMapping("/feign/client/login/user/getUserByEmail")
    SysLoginUser getUserByEmail(@RequestParam("email") String email);

    /**
     * 根据手机号获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/24 13:24
     **/
    @PostMapping("/feign/client/login/user/getClientUserByPhone")
    ClientLoginUser getClientUserByPhone(@RequestParam("phone") String phone);

    /**
     * 根据邮箱获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/6/22 12:36
     **/
    @PostMapping("/feign/client/login/user/getClientUserByEmail")
    ClientLoginUser getClientUserByEmail(@RequestParam("email") String email);

    /**
     * 根据用户id获取用户集合
     *
     * @author xuyuxiang
     * @date 2026/8/19 18:06
     */
    @PostMapping("/feign/client/login/user/listUserByUserIdList")
    String listUserByUserIdList(@RequestParam("userIdList") List<String> userIdList);

    /**
     * 根据用户id获取角色集合
     *
     * @author xuyuxiang
     * @date 2026/7/15 17:00
     */
    @PostMapping("/feign/client/login/user/getRoleListByUserId")
    String getRoleListByUserId(@RequestParam("userId") String userId);

    /**
     * 根据角色id和用户id集合获取按钮码集合
     *
     * @author xuyuxiang
     * @date 2026/8/2 16:18
     */
    @PostMapping("/feign/client/login/user/getButtonCodeListListByUserAndRoleIdList")
    List<String> getButtonCodeListListByUserAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList);

    /**
     * 根据角色id和用户id集合获取移动端按钮码集合
     *
     * @author xuyuxiang
     * @date 2026/8/25 12:54
     */
    @PostMapping("/feign/client/login/user/getMobileButtonCodeListListByUserIdAndRoleIdList")
    List<String> getMobileButtonCodeListListByUserIdAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList);

    /**
     * 根据角色id和用户id集合获取权限集合
     *
     * @author xuyuxiang
     * @date 2026/7/13 9:45
     */
    @PostMapping("/feign/client/login/user/getPermissionListByUserIdAndRoleIdList")
    String getPermissionListByUserIdAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList,
                                                  @RequestParam("orgId") String orgId);

    /**
     * 更新用户的登录时间和登录ip等信息
     *
     * @author xuyuxiang
     * @date 2026/8/7 13:48
     */
    @PostMapping("/feign/client/login/user/updateUserLoginInfo")
    void updateUserLoginInfo(@RequestParam("userId") String userId,
                             @RequestParam("device") String device);

    /**
     * 使用手机号创建B端用户
     *
     * @author xuyuxiang
     * @date 2026/7/26 15:15
     **/
    @PostMapping("/feign/client/login/user/createUserWithPhone")
    SysLoginUser createUserWithPhone(@RequestParam("phone") String phone);

    /**
     * 使用手机号创建C端用户
     *
     * @author xuyuxiang
     * @date 2026/7/12 13:21
     **/
    @PostMapping("/feign/client/login/user/createClientUserWithPhone")
    ClientLoginUser createClientUserWithPhone(@RequestParam("phone") String phone);

    /**
     * 使用邮箱创建B端用户
     *
     * @author xuyuxiang
     * @date 2026/7/5 10:12
     **/
    @PostMapping("/feign/client/login/user/createUserWithEmail")
    SysLoginUser createUserWithEmail(@RequestParam("email") String email);

    /**
     * 使用邮箱创建C端用户
     *
     * @author xuyuxiang
     * @date 2026/7/5 14:51
     **/
    @PostMapping("/feign/client/login/user/createClientUserWithEmail")
    ClientLoginUser createClientUserWithEmail(@RequestParam("email") String email);

    /**
     * 执行注册
     *
     * @author xuyuxiang
     * @date 2026/6/8 15:21
     **/
    @PostMapping("/feign/client/login/user/doRegister")
    void doRegister(@RequestParam("account") String account,
                    @RequestParam("password") String password,
                    @RequestParam(value = "parentUserId", required = false) String parentUserId);

}
