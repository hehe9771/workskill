/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.provider;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.pojo.ClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.client.modular.user.entity.ClientUser;
import vip.ql.client.modular.user.service.ClientUserService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * C端登录用户API接口实现类
 *
 * @author xuyuxiang
 **/
@Service("clientLoginUserApi")
public class ClientLoginUserApiProvider implements SaBaseLoginUserApi {

    @Resource
    private ClientUserService clientUserService;

    /**
     * 不实现B端用户信息
     *
     * @author xuyuxiang
     * @date 2026/8/24 13:51
     **/
    @Override
    public SaBaseLoginUser getUserById(String id) {
        return null;
    }

    /**
     * 根据id获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/13 9:45
     **/
    @Override
    public SaBaseClientLoginUser getClientUserById(String id) {
        return clientUserService.getUserById(id);
    }

    /**
     * 不实现B端用户信息
     *
     * @author xuyuxiang
     * @date 2026/7/23 17:36
     **/
    @Override
    public SaBaseLoginUser getUserByAccount(String account) {
        return null;
    }

    /**
     * 根据账号获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/6/7 9:54
     **/
    @Override
    public ClientLoginUser getClientUserByAccount(String account) {
        return clientUserService.getUserByAccount(account);
    }

    /**
     * 不实现B端用户信息
     *
     * @author xuyuxiang
     * @date 2026/7/12 17:00
     **/
    @Override
    public SaBaseLoginUser getUserByPhone(String phone) {
        return null;
    }

    @Override
    public SaBaseLoginUser getUserByEmail(String email) {
        return null;
    }

    /**
     * 根据手机号获取C端用户信息，查不到则返回null
     *
     * @author xuyuxiang
     * @date 2026/7/30 12:48
     **/
    @Override
    public SaBaseClientLoginUser getClientUserByPhone(String phone) {
        return clientUserService.getUserByPhone(phone);
    }

    @Override
    public SaBaseClientLoginUser getClientUserByEmail(String email) {
        return clientUserService.getUserByEmail(email);
    }

    /**
     * 根据用户id获取用户集合
     *
     * @author xuyuxiang
     * @date 2026/6/17 13:18
     */
    @Override
    public List<JSONObject> listUserByUserIdList(List<String> userIdList) {
        List<Long> ids = userIdList == null ? List.of() : userIdList.stream()
                .filter(id -> id != null && !id.isBlank())
                .map(Long::valueOf)
                .collect(Collectors.toList());
        return clientUserService.listByIds(ids).stream().map(JSONUtil::parseObj).collect(Collectors.toList());
    }

    /**
     * 根据用户id获取角色集合
     *
     * @author xuyuxiang
     * @date 2026/8/12 18:24
     */
    @Override
    public List<JSONObject> getRoleListByUserId(String userId) {
        // TODO C端用户暂无角色
        return CollectionUtil.newArrayList();
    }

    /**
     * 根据角色id和用户id集合获取按钮码集合
     *
     * @author xuyuxiang
     * @date 2026/7/21 11:06
     */
    @Override
    public List<String> getButtonCodeListListByUserAndRoleIdList(List<String> userAndRoleIdList) {
        // TODO C端用户暂无按钮码
        return CollectionUtil.newArrayList();
    }

    /**
     * 根据角色id和用户id集合获取移动端按钮码集合
     *
     * @author xuyuxiang
     * @date 2026/7/29 14:54
     */
    @Override
    public List<String> getMobileButtonCodeListListByUserIdAndRoleIdList(List<String> userAndRoleIdList) {
        // TODO C端用户暂无移动端按钮码
        return CollectionUtil.newArrayList();
    }

    /**
     * 根据角色id和用户id集合获取权限集合
     *
     * @author xuyuxiang
     * @date 2026/8/10 15:21
     */
    @Override
    public List<JSONObject> getPermissionListByUserIdAndRoleIdList(List<String> userAndRoleIdList, String orgId) {
        // TODO C端用户暂无权限码
        return CollectionUtil.newArrayList();
    }

    /**
     * 更新用户的登录时间和登录ip等信息
     *
     * @author xuyuxiang
     * @date 2026/8/9 16:18
     */
    @Override
    public void updateUserLoginInfo(String userId, String device) {
        updateUserLoginInfo(userId, device, null);
    }

    @Override
    public void updateUserLoginInfo(String userId, String device, String loginChannel) {
        clientUserService.updateUserLoginInfo(parseId(userId), device, loginChannel);
    }

    @Override
    public void recordClientLoginFail(String userId) {
        recordClientLoginFail(userId, "PASSWORD");
    }

    @Override
    public void recordClientLoginFail(String userId, String loginChannel) {
        clientUserService.recordClientLoginFail(parseId(userId), loginChannel);
    }

    @Override
    public void recordClientSessionEvent(String userId, String actionType) {
        clientUserService.recordClientSessionEvent(parseId(userId), actionType);
    }

    @Override
    public SaBaseLoginUser createUserWithPhone(String phone) {
        return null;
    }

    @Override
    public SaBaseClientLoginUser createClientUserWithPhone(String phone) {
        ClientUser clientUser = clientUserService.createUserWithPhone(phone);
        return BeanUtil.copyProperties(clientUser, ClientLoginUser.class);
    }

    @Override
    public SaBaseClientLoginUser createClientUserForWx(String unionId) {
        ClientUser clientUser = clientUserService.createUserForWx(unionId);
        return BeanUtil.copyProperties(clientUser, ClientLoginUser.class);
    }

    @Override
    public void applyClientWxProfile(String userId, String nickname, String avatar, String phone) {
        clientUserService.applyWxProfile(parseId(userId), nickname, avatar, phone);
    }

    @Override
    public SaBaseLoginUser createUserWithEmail(String email) {
        return null;
    }

    @Override
    public SaBaseClientLoginUser createClientUserWithEmail(String email) {
        ClientUser clientUser = clientUserService.createUserWithEmail(email);
        return BeanUtil.copyProperties(clientUser, ClientLoginUser.class);
    }

    @Override
    public void doRegister(String account, String password) {
        clientUserService.doRegister(account, password);
    }

    @Override
    public void doRegister(String account, String password, String parentUserId) {
        clientUserService.doRegister(account, password, parseId(parentUserId));
    }

    @Override
    public void restoreCancelledClientUser(String userId) {
        clientUserService.restoreCancelledAccount(parseId(userId));
    }

    /**
     * C端用户无数据范围，不实现
     *
     * @author yubaoshan
     * @date 2026/6/6 17:15
     **/
    @Override
    public void refreshUserDataScope(String userId, List<SaBaseLoginUser.DataScope> dataScopeList) {
        // C端用户无数据范围，无需刷新预计算表
    }

    private static Long parseId(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return Long.valueOf(id);
    }

    @Override
    public void refreshOnlineUserPermission(String userId) {
        // C端用户暂无数据权限机制，无需刷新
    }
}
