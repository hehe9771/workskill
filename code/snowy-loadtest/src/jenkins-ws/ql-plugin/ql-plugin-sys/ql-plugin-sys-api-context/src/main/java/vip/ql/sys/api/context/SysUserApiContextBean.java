/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.sys.api.context;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.sys.api.SysUserApi;
import vip.ql.sys.feign.SysUserFeign;

import java.util.List;

/**
 * 用户Api上下文Bean
 *
 * @author dongxiayu
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class SysUserApiContextBean implements SysUserApi {

    private final SysUserFeign sysUserFeign;

    /**
     * 根据用户id获取用户对象，没有则返回null
     *
     * @param userId
     * @author dongxiayu
     * @date 2026/7/20 18:24
     */
    @Override
    public JSONObject getUserByIdWithoutException(String userId) {
        String feignResp = sysUserFeign.getUserByIdWithoutException(userId);
        JSONObject resp = JSONUtil.parseObj(feignResp);
        return resp;
    }

    /**
     * 根据用户id获取用户对象列表，没有的则为空，都没有则返回空集合
     *
     * @param userIdList
     * @author dongxiayu
     * @date 2026/6/20 15:51
     */
    @Override
    public List<JSONObject> getUserListByIdListWithoutException(List<String> userIdList) {
        String feignResp = sysUserFeign.getUserListByIdListWithoutException(userIdList);
        JSONArray jsonArray = new JSONArray(feignResp);
        List<JSONObject> resp = jsonArray.toList(JSONObject.class);
        return resp;
    }

    /**
     * 根据用户id获取用户对象，没有则抛出异常
     *
     * @param userId
     * @author dongxiayu
     * @date 2026/8/15 10:51
     */
    @Override
    public JSONObject getUserByIdWithException(String userId) {
        String feignResp = sysUserFeign.getUserByIdWithoutException(userId);
        JSONObject resp = JSONUtil.parseObj(feignResp);
        return resp;
    }

    /**
     * 根据用户id获取用户对象列表，只要有一个没有则抛出异常
     *
     * @param userIdList
     * @author dongxiayu
     * @date 2026/7/10 17:45
     */
    @Override
    public List<JSONObject> getUserListByIdWithException(List<String> userIdList) {
        String feignResp = sysUserFeign.getUserListByIdWithException(userIdList);
        JSONArray jsonArray = new JSONArray(feignResp);
        List<JSONObject> resp = jsonArray.toList(JSONObject.class);
        return resp;
    }

    /**
     * 获取用户拥有角色
     *
     * @param userId
     * @author dongxiayu
     * @date 2026/6/25 15:45
     */
    @Override
    public List<String> ownRole(String userId) {
        String feignResp = sysUserFeign.ownRole(userId);
        JSONArray jsonArray = new JSONArray(feignResp);
        List<String> resp = jsonArray.toList(String.class);
        return resp;
    }

    /**
     * 给用户授权角色
     *
     * @param userId
     * @param roleIdList
     * @author dongxiayu
     * @date 2026/8/12 16:12
     */
    @Override
    public void grantRole(String userId, List<String> roleIdList) {
        sysUserFeign.grantRole(userId, roleIdList);
    }

    /**
     * 根据组织id集合获取组织下用户id集合
     *
     * @param orgIdList
     * @author dongxiayu
     * @date 2026/6/15 15:18
     */
    @Override
    public List<String> getUserIdListByOrgIdList(String initiator, List<String> orgIdList) {
        String feignResp = sysUserFeign.getUserIdListByOrgIdList(initiator, orgIdList);
        JSONArray jsonArray = new JSONArray(feignResp);
        List<String> resp = jsonArray.toList(String.class);
        return resp;
    }

    /**
     * 根据职位id集合获取职位下用户id集合
     *
     * @param positionIdList
     * @author dongxiayu
     * @date 2026/6/6 16:36
     */
    @Override
    public List<String> getUserIdListByPositionIdList(String initiator, List<String> positionIdList) {
        String feignResp = sysUserFeign.getUserIdListByPositionIdList(initiator, positionIdList);
        JSONArray jsonArray = new JSONArray(feignResp);
        List<String> resp = jsonArray.toList(String.class);
        return resp;
    }

    /**
     * 根据用户id和组织id和职位id和主管层级获取上级主管id
     *
     * @param userIdList
     * @param initiator
     * @param orgId
     * @param supervisorLevel
     * @author xuyuxiang
     * @date 2026/8/21 9:15
     */
    @Override
    public JSONObject getSupervisorIdBySupervisorLevel(String initiator, List<String> userIdList, String orgId, String supervisorLevel) {
        String feignResp = sysUserFeign.getSupervisorIdBySupervisorLevel(initiator, userIdList, orgId, supervisorLevel);
        JSONObject resp = JSONUtil.parseObj(feignResp);
        return resp;
    }

    /**
     * 根据用户id和组织id和职位id和终点主管层级获取上级主管id集合
     *
     * @param initiator
     * @param orgId
     * @param endLevel
     * @author xuyuxiang
     * @date 2026/6/6 9:06
     */
    @Override
    public List<String> getMulSupervisorIdListByEndLevel(String initiator, String orgId, String endLevel) {
        String feignResp = sysUserFeign.getMulSupervisorIdListByEndLevel(initiator, orgId, endLevel);
        JSONArray jsonArray = new JSONArray(feignResp);
        List<String> resp = jsonArray.toList(String.class);
        return resp;
    }

    /**
     * 获取用户选择器
     *
     * @param orgId
     * @param searchKey
     * @author dongxiayu
     * @date 2026/7/7 10:45
     */
    @Override
    public Page<JSONObject> userSelector(String orgId, String searchKey) {
        long current = CommonPageRequest.defaultPage().getCurrent();
        long size = CommonPageRequest.defaultPage().getSize();
        String feignResp = sysUserFeign.userSelector(Convert.toInt(current), Convert.toInt(size), orgId, searchKey);
        Page<JSONObject> resp = (Page<JSONObject>) JSONUtil.toBean(feignResp,Page.class);
        return resp;
    }

    /**
     * 获取用户列表（排除当前用户）
     *
     * @author xuyuxiang
     * @date 2026/7/8 16:48
     **/
    @Override
    public List<JSONObject> listUserWithoutCurrent() {
        String feignResp = sysUserFeign.listUserWithoutCurrent();
        return JSONUtil.toBean(feignResp, new TypeReference<>() {}, true);
    }

    /**
     * 获取用户的职位列表
     *
     * @author xuyuxiang
     * @date 2026/6/21 15:51
     **/
    @Override
    public List<JSONObject> getPositionListByUserId(String userId) {
        String feignResp = sysUserFeign.getPositionListByUserId(userId);
        return JSONUtil.toBean(feignResp, new TypeReference<>() {}, true);
    }

    @Override
    public JSONObject getOrCreateSysUserExt(String userId) {
        String feignResp = sysUserFeign.getOrCreateSysUserExt(userId);
        JSONObject resp = JSONUtil.parseObj(feignResp);
        return resp;
    }
}
