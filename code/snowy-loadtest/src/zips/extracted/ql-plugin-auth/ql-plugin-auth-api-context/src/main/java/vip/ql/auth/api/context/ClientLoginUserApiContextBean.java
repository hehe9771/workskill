/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.api.context;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.auth.feign.ClientLoginUserFeign;

import java.util.List;


/**
 * C端登录用户API 上下文
 *
 * @author lyq
 */
@Slf4j
@RequiredArgsConstructor
@Component("clientLoginUserApi")
public class ClientLoginUserApiContextBean implements SaBaseLoginUserApi {

    private final ClientLoginUserFeign clientLoginUserFeign;

    /**
     * 根据id获取B端用户信息，查不到则返回null
     *
     * @param id
     * @author xuyuxiang
     * @date 2026/7/20 13:15
     */
    @Override
    public SaBaseLoginUser getUserById(String id) {
        return this.clientLoginUserFeign.getUserById(id);
    }

    /**
     * 根据id获取C端用户信息，查不到则返回null
     *
     * @param id
     * @author xuyuxiang
     * @date 2026/7/7 11:12
     */
    @Override
    public SaBaseClientLoginUser getClientUserById(String id) {
        return this.clientLoginUserFeign.getClientUserById(id);
    }

    /**
     * 根据账号获取B端用户信息，查不到则返回null
     *
     * @param account
     * @author xuyuxiang
     * @date 2026/8/29 11:00
     */
    @Override
    public SaBaseLoginUser getUserByAccount(String account) {
        return this.clientLoginUserFeign.getUserByAccount(account);
    }

    /**
     * 根据账号获取C端用户信息，查不到则返回null
     *
     * @param account
     * @author xuyuxiang
     * @date 2026/7/8 17:24
     */
    @Override
    public SaBaseClientLoginUser getClientUserByAccount(String account) {
        return this.clientLoginUserFeign.getClientUserByPhone(account);
    }

    /**
     * 根据手机号获取B端用户信息，查不到则返回null
     *
     * @param phone
     * @author xuyuxiang
     * @date 2026/7/9 15:00
     */
    @Override
    public SaBaseLoginUser getUserByPhone(String phone) {
        return this.clientLoginUserFeign.getUserByPhone(phone);
    }

    /**
     * 根据邮箱获取B端用户信息，查不到则返回null
     *
     * @param email
     * @author xuyuxiang
     * @date 2026/8/20 15:15
     */
    @Override
    public SaBaseLoginUser getUserByEmail(String email) {
        return this.clientLoginUserFeign.getUserByEmail(email);
    }

    /**
     * 根据手机号获取C端用户信息，查不到则返回null
     *
     * @param phone
     * @author xuyuxiang
     * @date 2026/7/27 18:15
     */
    @Override
    public SaBaseClientLoginUser getClientUserByPhone(String phone) {
        return this.clientLoginUserFeign.getClientUserByAccount(phone);
    }

    /**
     * 根据邮箱获取C端用户信息，查不到则返回null
     *
     * @param email
     * @author xuyuxiang
     * @date 2026/7/23 11:12
     */
    @Override
    public SaBaseClientLoginUser getClientUserByEmail(String email) {
        return this.clientLoginUserFeign.getClientUserByEmail(email);
    }

    /**
     * 根据用户id获取用户集合
     *
     * @param userIdList
     * @author xuyuxiang
     * @date 2026/8/13 16:12
     */
    @Override
    public List<JSONObject> listUserByUserIdList(List<String> userIdList) {
        String feignResp = this.clientLoginUserFeign.listUserByUserIdList(userIdList);
        List<JSONObject> resp = null;
        if(StrUtil.isNotBlank(feignResp)){
            resp = (List<JSONObject>) JSONUtil.toBean(feignResp,List.class);
        }
        return resp;
    }

    /**
     * 根据用户id获取角色集合
     *
     * @param userId
     * @author xuyuxiang
     * @date 2026/7/2 13:48
     */
    @Override
    public List<JSONObject> getRoleListByUserId(String userId) {
        String feignResp = this.clientLoginUserFeign.getRoleListByUserId(userId);
        List<JSONObject> resp = null;
        if(StrUtil.isNotBlank(feignResp)){
            resp = (List<JSONObject>) JSONUtil.toBean(feignResp,List.class);
        }
        return resp;
    }

    /**
     * 根据角色id和用户id集合获取按钮码集合
     *
     * @param userAndRoleIdList
     * @author xuyuxiang
     * @date 2026/8/31 15:48
     */
    @Override
    public List<String> getButtonCodeListListByUserAndRoleIdList(List<String> userAndRoleIdList) {
        return this.clientLoginUserFeign.getButtonCodeListListByUserAndRoleIdList(userAndRoleIdList);
    }

    /**
     * 根据角色id和用户id集合获取移动端按钮码集合
     *
     * @param userAndRoleIdList
     * @author xuyuxiang
     * @date 2026/7/7 13:27
     */
    @Override
    public List<String> getMobileButtonCodeListListByUserIdAndRoleIdList(List<String> userAndRoleIdList) {
        return this.clientLoginUserFeign.getMobileButtonCodeListListByUserIdAndRoleIdList(userAndRoleIdList);
    }

    /**
     * 根据角色id和用户id集合获取权限集合
     *
     * @param userAndRoleIdList
     * @param orgId
     * @author xuyuxiang
     * @date 2026/7/23 10:30
     */
    @Override
    public List<JSONObject> getPermissionListByUserIdAndRoleIdList(List<String> userAndRoleIdList, String orgId) {
        String feignResp = this.clientLoginUserFeign.getPermissionListByUserIdAndRoleIdList(userAndRoleIdList, orgId);
        List<JSONObject> resp = null;
        if(StrUtil.isNotBlank(feignResp)){
            resp = (List<JSONObject>) JSONUtil.toBean(feignResp,List.class);
        }
        return resp;
    }

    /**
     * 更新用户的登录时间和登录ip等信息
     *
     * @param userId
     * @param device
     * @author xuyuxiang
     * @date 2026/6/23 10:18
     */
    @Override
    public void updateUserLoginInfo(String userId, String device) {
        this.clientLoginUserFeign.updateUserLoginInfo(userId, device);
    }

    /**
     * 使用手机号创建B端用户
     *
     * @param phone
     * @author xuyuxiang
     * @date 2026/8/15 16:00
     */
    @Override
    public SaBaseLoginUser createUserWithPhone(String phone) {
        return this.clientLoginUserFeign.createUserWithPhone(phone);
    }

    /**
     * 使用手机号创建C端用户
     *
     * @param phone
     * @author xuyuxiang
     * @date 2026/8/30 13:12
     */
    @Override
    public SaBaseClientLoginUser createClientUserWithPhone(String phone) {
        return this.clientLoginUserFeign.createClientUserWithPhone(phone);
    }

    /**
     * 使用邮箱创建B端用户
     *
     * @param email
     * @author xuyuxiang
     * @date 2026/7/1 13:48
     */
    @Override
    public SaBaseLoginUser createUserWithEmail(String email) {
        return this.clientLoginUserFeign.createUserWithEmail(email);
    }

    /**
     * 使用邮箱创建C端用户
     *
     * @param email
     * @author xuyuxiang
     * @date 2026/6/1 17:42
     */
    @Override
    public SaBaseClientLoginUser createClientUserWithEmail(String email) {
        return this.clientLoginUserFeign.createClientUserWithEmail(email);
    }

    /**
     * 执行注册
     *
     * @param account
     * @param password
     * @author xuyuxiang
     * @date 2026/7/28 12:06
     */
    @Override
    public void doRegister(String account, String password) {
        this.clientLoginUserFeign.doRegister(account, password, null);
    }

    @Override
    public void doRegister(String account, String password, String parentUserId) {
        this.clientLoginUserFeign.doRegister(account, password, parentUserId);
    }

    /**
     * C端用户无数据范围，不实现
     *
     * @author yubaoshan
     * @date 2026/7/11 15:24
     **/
    @Override
    public void refreshUserDataScope(String userId, List<SaBaseLoginUser.DataScope> dataScopeList) {
        // C端用户无数据范围，无需刷新预计算表
    }

    /**
     * 刷新在线用户的权限缓存（Session），权限变更后调用，确保实时生效。
     * 如果用户不在线则跳过。
     *
     * @param userId 用户ID
     * @author xuyuxiang
     * @date 2026/7/15 14:18
     */
    @Override
    public void refreshOnlineUserPermission(String userId) {
        // C端用户无数据范围，无需刷新预计算表
    }
}
