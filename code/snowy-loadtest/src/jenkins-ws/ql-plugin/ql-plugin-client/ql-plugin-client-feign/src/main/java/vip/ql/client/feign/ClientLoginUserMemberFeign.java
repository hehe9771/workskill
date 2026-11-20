/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.auth.core.pojo.ClientLoginUserFeignDto;
import vip.ql.auth.core.pojo.ClientWxProfileParam;
import vip.ql.common.consts.FeignConstant;

import java.util.List;

/**
 * C 端登录用户 Feign，指向 ql-member-app。
 * 不混 B 端 SysLoginUser；B 端仍走 {@code ClientLoginUserFeign} / WEB_APP。
 **/
@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "ClientLoginUserMemberFeign", primary = false)
public interface ClientLoginUserMemberFeign {

    @PostMapping("/feign/client/login/user/getClientUserById")
    ClientLoginUserFeignDto getClientUserById(@RequestParam("id") String id);

    @PostMapping("/feign/client/login/user/getClientUserByAccount")
    ClientLoginUserFeignDto getClientUserByAccount(@RequestParam("account") String account);

    @PostMapping("/feign/client/login/user/getClientUserByPhone")
    ClientLoginUserFeignDto getClientUserByPhone(@RequestParam("phone") String phone);

    @PostMapping("/feign/client/login/user/getClientUserByEmail")
    ClientLoginUserFeignDto getClientUserByEmail(@RequestParam("email") String email);

    @PostMapping("/feign/client/login/user/listUserByUserIdList")
    String listUserByUserIdList(@RequestParam("userIdList") List<String> userIdList);

    @PostMapping("/feign/client/login/user/getRoleListByUserId")
    String getRoleListByUserId(@RequestParam("userId") String userId);

    @PostMapping("/feign/client/login/user/getButtonCodeListListByUserAndRoleIdList")
    List<String> getButtonCodeListListByUserAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList);

    @PostMapping("/feign/client/login/user/getMobileButtonCodeListListByUserIdAndRoleIdList")
    List<String> getMobileButtonCodeListListByUserIdAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList);

    @PostMapping("/feign/client/login/user/getPermissionListByUserIdAndRoleIdList")
    String getPermissionListByUserIdAndRoleIdList(@RequestParam("userAndRoleIdList") List<String> userAndRoleIdList,
                                                  @RequestParam(value = "orgId", required = false) String orgId);

    @PostMapping("/feign/client/login/user/updateUserLoginInfo")
    void updateUserLoginInfo(@RequestParam("userId") String userId,
                             @RequestParam("device") String device,
                             @RequestParam(value = "loginChannel", required = false) String loginChannel);

    @PostMapping("/feign/client/login/user/recordClientLoginFail")
    void recordClientLoginFail(@RequestParam("userId") String userId,
                               @RequestParam(value = "loginChannel", required = false) String loginChannel);

    @PostMapping("/feign/client/login/user/recordClientSessionEvent")
    void recordClientSessionEvent(@RequestParam("userId") String userId,
                                  @RequestParam("actionType") String actionType);

    @PostMapping("/feign/client/login/user/createClientUserWithPhone")
    ClientLoginUserFeignDto createClientUserWithPhone(@RequestParam("phone") String phone);

    @PostMapping("/feign/client/login/user/createClientUserForWx")
    ClientLoginUserFeignDto createClientUserForWx(@RequestParam("unionId") String unionId);

    @PostMapping("/feign/client/login/user/applyClientWxProfile")
    void applyClientWxProfile(@RequestBody ClientWxProfileParam param);

    @PostMapping("/feign/client/login/user/createClientUserWithEmail")
    ClientLoginUserFeignDto createClientUserWithEmail(@RequestParam("email") String email);

    @PostMapping("/feign/client/login/user/doRegister")
    void doRegister(@RequestParam("account") String account,
                    @RequestParam("password") String password,
                    @RequestParam(value = "parentUserId", required = false) String parentUserId);

    @PostMapping("/feign/client/login/user/restoreCancelledClientUser")
    void restoreCancelledClientUser(@RequestParam("userId") String userId);
}
