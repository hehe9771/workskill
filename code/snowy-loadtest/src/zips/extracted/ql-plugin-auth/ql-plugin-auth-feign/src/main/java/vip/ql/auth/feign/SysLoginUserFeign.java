/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.auth.core.pojo.ClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.auth.core.pojo.SysLoginUser;
import vip.ql.common.consts.FeignConstant;

import java.util.List;

/**
 * SysLoginUserFeign
 *
 * @author dongxiayu
 */
@FeignClient(name= FeignConstant.WEB_APP, contextId = "SysLoginUserFeign")
public interface SysLoginUserFeign {

    /**
     * 根据id获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/14 12:27
     **/
    @PostMapping("/feign/sys/login/user/getUserById")
    SysLoginUser getUserById(@RequestParam("id") String id);

    /**
     * 根据id获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/3 10:21
     **/
    @PostMapping("/feign/sys/login/user/getClientUserById")
    ClientLoginUser getClientUserById(@RequestParam("id") String id);

    /**
     * 根据账号获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/28 11:00
     **/
    @PostMapping("/feign/sys/login/user/getUserByAccount")
    SysLoginUser getUserByAccount(@RequestParam("account") String account);

    /**
     * 根据账号获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/30 14:48
     **/
    @PostMapping("/feign/sys/login/user/getClientUserByAccount")
    ClientLoginUser getClientUserByAccount(@RequestParam("account") String account);

    /**
     * 根据手机号获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/18 16:42
     **/
    @PostMapping("/feign/sys/login/user/getUserByPhone")
    SysLoginUser getUserByPhone(@RequestParam("phone") String phone);

    /**
     * 根据邮箱获取B端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/30 9:15
     **/
    @PostMapping("/feign/sys/login/user/getUserByEmail")
    SysLoginUser getUserByEmail(@RequestParam("email") String email);

    /**
     * 根据手机号获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/17 13:24
     **/
    @PostMapping("/feign/sys/login/user/getClientUserByPhone")
    ClientLoginUser getClientUserByPhone(@RequestParam("phone") String phone);

    /**
     * 根据邮箱获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/14 12:12
     **/
    @PostMapping("/feign/sys/login/user/getClientUserByEmail")
    ClientLoginUser getClientUserByEmail(@RequestParam("email") String email);

    /**
     * 根据用户id获取用户集合
     *
     * @author xuyuxiang
     * @date 2026/6/1 15:00
     */
    @PostMapping("/feign/sys/login/user/listUserByUserIdList")
    String listUserByUserIdList(@RequestParam("userIdList") List<String> userIdList);

    /**
     * 根据用户id获取角色集合
     *
     * @author xuyuxiang
     * @date 2026/6/24 17:45
     */
    @PostMapping("/feign/sys/login/user/getRoleListByUserId")
    String getRoleListByUserId(@RequestParam("userId") String userId);

    /**
     * 根据角色id和用户id集合获取按钮码集合
     *
     * @author xuyuxiang
     * @date 2026/6/24 15:45
     */
    @PostMapping("/feign/sys/login/user/getButtonCodeListListByUserAndRoleIdList")
    List<String> getButtonCodeListListByUserAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList);

    /**
     * 根据角色id和用户id集合获取移动端按钮码集合
     *
     * @author xuyuxiang
     * @date 2026/6/24 12:30
     */
    @PostMapping("/feign/sys/login/user/getMobileButtonCodeListListByUserIdAndRoleIdList")
    List<String> getMobileButtonCodeListListByUserIdAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList);

    /**
     * 根据角色id和用户id集合获取权限集合
     *
     * @author xuyuxiang
     * @date 2026/8/15 12:45
     */
    @PostMapping("/feign/sys/login/user/getPermissionListByUserIdAndRoleIdList")
    String getPermissionListByUserIdAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList,
                                                  @RequestParam("orgId") String orgId);

    /**
     * 更新用户的登录时间和登录ip等信息
     *
     * @author xuyuxiang
     * @date 2026/6/5 18:00
     */
    @PostMapping("/feign/sys/login/user/updateUserLoginInfo")
    void updateUserLoginInfo(@RequestParam("userId") String userId,
                             @RequestParam("device") String device);

    /**
     * 使用手机号创建B端用户
     *
     * @author xuyuxiang
     * @date 2026/7/7 18:15
     **/
    @PostMapping("/feign/sys/login/user/createUserWithPhone")
    SysLoginUser createUserWithPhone(@RequestParam("phone") String phone);

    /**
     * 使用手机号创建C端用户
     *
     * @author xuyuxiang
     * @date 2026/8/30 12:18
     **/
    @PostMapping("/feign/sys/login/user/createClientUserWithPhone")
    ClientLoginUser createClientUserWithPhone(@RequestParam("phone") String phone);

    /**
     * 使用邮箱创建B端用户
     *
     * @author xuyuxiang
     * @date 2026/6/5 15:27
     **/
    @PostMapping("/feign/sys/login/user/createUserWithEmail")
    SysLoginUser createUserWithEmail(@RequestParam("email") String email);

    /**
     * 使用邮箱创建C端用户
     *
     * @author xuyuxiang
     * @date 2026/6/6 9:48
     **/
    @PostMapping("/feign/sys/login/user/createClientUserWithEmail")
    ClientLoginUser createClientUserWithEmail(@RequestParam("email") String email);

    /**
     * 执行注册
     *
     * @author xuyuxiang
     * @date 2026/8/2 15:00
     **/
    @PostMapping("/feign/sys/login/user/doRegister")
    void doRegister(@RequestParam("account") String account,
                    @RequestParam("password") String password);

    /**
     * 刷新用户数据范围预计算表
     *
     * @author yubaoshan
     * @date 2026/7/28 16:15
     **/
    @PostMapping("/feign/sys/login/user/refreshUserDataScope")
    void refreshUserDataScope(@RequestParam("userId") String userId,
                              @RequestParam("dataScopeList") List<SaBaseLoginUser.DataScope> dataScopeList);

    /**
     * 刷新用户数据范围预计算表
     *
     * @author yubaoshan
     * @date 2026/8/31 13:18
     **/
    @PostMapping("/feign/sys/login/user/refreshOnlineUserPermission")
    void refreshOnlineUserPermission(@RequestParam("userId") String userId);

}
