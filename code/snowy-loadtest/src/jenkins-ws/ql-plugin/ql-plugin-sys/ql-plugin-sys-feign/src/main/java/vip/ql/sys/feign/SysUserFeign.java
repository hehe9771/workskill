/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.sys.feign;

import cn.hutool.json.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;

import java.util.List;

/**
 * 用户Feign
 *
 * @author dongxiayu
 */
@FeignClient(name= FeignConstant.WEB_APP, contextId = "SysUserFeign")
public interface SysUserFeign {

    /**
     * 根据用户id获取用户对象，没有则返回null
     *
     * @author dongxiayu
     * @date 2026/8/16 18:51
     **/
    @RequestMapping("/feign/sys/user/getUserByIdWithoutException")
    String getUserByIdWithoutException(@RequestParam(value = "userId",required = false) String userId);

    /**
     * 根据用户id获取用户对象列表，没有的则为空，都没有则返回空集合
     *
     * @author dongxiayu
     * @date 2026/6/12 11:48
     **/
    @RequestMapping("/feign/sys/user/getUserListByIdListWithoutException")
    String getUserListByIdListWithoutException(@RequestParam(value = "userIdList",required = false) List<String> userIdList);

    /**
     * 根据用户id获取用户对象，没有则抛出异常
     *
     * @author dongxiayu
     * @date 2026/6/23 18:54
     **/
    @RequestMapping("/feign/sys/user/getUserByIdWithException")
    String getUserByIdWithException(@RequestParam(value = "userId",required = false) String userId);

    /**
     * 根据用户id获取用户对象列表，只要有一个没有则抛出异常
     *
     * @author dongxiayu
     * @date 2026/6/13 14:06
     **/
    @RequestMapping("/feign/sys/user/getUserListByIdWithException")
    String getUserListByIdWithException(@RequestParam(value = "userIdList",required = false) List<String> userIdList);

    /**
     * 获取用户拥有角色
     *
     * @author dongxiayu
     * @date 2026/7/22 14:21
     */
    @RequestMapping("/feign/sys/user/ownRole")
    String ownRole(@RequestParam(value = "userId",required = false) String userId);

    /**
     * 给用户授权角色
     *
     * @author dongxiayu
     * @date 2026/7/26 16:15
     */
    @RequestMapping("/feign/sys/user/grantRole")
    void grantRole(@RequestParam(value = "userId",required = false) String userId,
                   @RequestParam(value = "roleIdList",required = false) List<String> roleIdList);

    /**
     * 根据组织id集合获取组织下用户id集合
     *
     * @author dongxiayu
     * @date 2026/8/21 15:30
     **/
    @RequestMapping("/feign/sys/user/getUserIdListByOrgIdList")
    String getUserIdListByOrgIdList(@RequestParam(value = "initiator",required = false) String initiator,
                                    @RequestParam(value = "orgIdList",required = false) List<String> orgIdList);

    /**
     * 根据职位id集合获取职位下用户id集合
     *
     * @author dongxiayu
     * @date 2026/6/11 18:42
     **/
    @RequestMapping("/feign/sys/user/getUserIdListByPositionIdList")
    String getUserIdListByPositionIdList(@RequestParam(value = "initiator",required = false) String initiator,
                                         @RequestParam(value = "positionIdList",required = false) List<String> positionIdList);

    /**
     * 根据用户id和组织id和职位id和主管层级获取上级主管id
     *
     * @author dongxiayu
     * @date 2026/6/20 17:48
     **/
    @RequestMapping("/feign/sys/user/getSupervisorIdBySupervisorLevel")
    String getSupervisorIdBySupervisorLevel(@RequestParam(value = "initiator",required = false) String initiator,
                                            @RequestParam(value = "userIdList",required = false) List<String> userIdList,
                                            @RequestParam(value = "orgId",required = false) String orgId,
                                            @RequestParam(value = "supervisorLevel",required = false) String supervisorLevel);

    /**
     * 根据用户id和组织id和职位id和终点主管层级获取上级主管id集合
     *
     * @author dongxiayu
     * @date 2026/7/13 10:30
     **/
    @RequestMapping("/feign/sys/user/getMulSupervisorIdListByEndLevel")
    String getMulSupervisorIdListByEndLevel(@RequestParam(value = "initiator",required = false) String initiator,
                                                  @RequestParam(value = "orgId",required = false) String orgId,
                                                  @RequestParam(value = "endLevel",required = false) String endLevel);

    /**
     * 获取用户选择器
     *
     * @author dongxiayu
     * @date 2026/6/7 16:12
     */
    @RequestMapping("/feign/sys/user/userSelector")
    String userSelector(@RequestParam(value = "current",required = false) Integer current,
                        @RequestParam(value = "size",required = false) Integer size,
                        @RequestParam("orgId") String orgId,
                        @RequestParam("searchKey") String searchKey);

    /**
     * 获取用户列表（排除当前用户）
     *
     * @author dongxiayu
     * @date 2026/7/25 17:24
     **/
    @RequestMapping("/feign/sys/user/listUserWithoutCurrent")
    String listUserWithoutCurrent();

    /**
     * 获取用户的职位列表
     *
     * @author dongxiayu
     * @date 2026/7/31 17:21
     **/
    @RequestMapping("/feign/sys/user/getPositionListByUserId")
    String getPositionListByUserId(@RequestParam(value = "userId") String userId);

    /**
     * 获取或创建用户扩展信息
     *
     * @author xuyuxiang
     * @date 2026/8/12 12:48
     **/
    @RequestMapping("/feign/sys/user/getOrCreateSysUserExt")
    String getOrCreateSysUserExt(@RequestParam(value = "userId") String userId);
}
