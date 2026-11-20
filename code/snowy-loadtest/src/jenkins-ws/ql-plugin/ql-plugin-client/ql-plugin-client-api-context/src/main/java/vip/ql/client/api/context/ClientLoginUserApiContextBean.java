/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.api.context;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.stereotype.Component;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.pojo.ClientLoginUserFeignDto;
import vip.ql.auth.core.pojo.ClientWxProfileParam;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.client.feign.ClientLoginUserMemberFeign;

import java.util.List;

/**
 * C 端登录用户 API 上下文：web 等无 client-func 的进程通过 Feign 调 ql-member-app。
 * member-app 已有 {@code clientLoginUserApi}（ClientLoginUserApiProvider），本 bean 不抢注。
 **/
@Component("clientLoginUserApi")
@RequiredArgsConstructor
@ConditionalOnMissingClass("vip.ql.client.modular.user.provider.ClientLoginUserApiProvider")
public class ClientLoginUserApiContextBean implements SaBaseLoginUserApi {

    private final ClientLoginUserMemberFeign clientLoginUserMemberFeign;

    @Override
    public SaBaseLoginUser getUserById(String id) {
        return null;
    }

    @Override
    public SaBaseClientLoginUser getClientUserById(String id) {
        return restore(clientLoginUserMemberFeign.getClientUserById(id));
    }

    @Override
    public SaBaseLoginUser getUserByAccount(String account) {
        return null;
    }

    @Override
    public SaBaseClientLoginUser getClientUserByAccount(String account) {
        return restore(clientLoginUserMemberFeign.getClientUserByAccount(account));
    }

    @Override
    public SaBaseLoginUser getUserByPhone(String phone) {
        return null;
    }

    @Override
    public SaBaseLoginUser getUserByEmail(String email) {
        return null;
    }

    @Override
    public SaBaseClientLoginUser getClientUserByPhone(String phone) {
        return restore(clientLoginUserMemberFeign.getClientUserByPhone(phone));
    }

    @Override
    public SaBaseClientLoginUser getClientUserByEmail(String email) {
        return restore(clientLoginUserMemberFeign.getClientUserByEmail(email));
    }

    @Override
    public List<JSONObject> listUserByUserIdList(List<String> userIdList) {
        return parseJsonList(clientLoginUserMemberFeign.listUserByUserIdList(userIdList));
    }

    @Override
    public List<JSONObject> getRoleListByUserId(String userId) {
        return parseJsonList(clientLoginUserMemberFeign.getRoleListByUserId(userId));
    }

    @Override
    public List<String> getButtonCodeListListByUserAndRoleIdList(List<String> userAndRoleIdList) {
        return clientLoginUserMemberFeign.getButtonCodeListListByUserAndRoleIdList(userAndRoleIdList);
    }

    @Override
    public List<String> getMobileButtonCodeListListByUserIdAndRoleIdList(List<String> userAndRoleIdList) {
        return clientLoginUserMemberFeign.getMobileButtonCodeListListByUserIdAndRoleIdList(userAndRoleIdList);
    }

    @Override
    public List<JSONObject> getPermissionListByUserIdAndRoleIdList(List<String> userAndRoleIdList, String orgId) {
        return parseJsonList(clientLoginUserMemberFeign.getPermissionListByUserIdAndRoleIdList(userAndRoleIdList, orgId));
    }

    @Override
    public void updateUserLoginInfo(String userId, String device) {
        updateUserLoginInfo(userId, device, null);
    }

    @Override
    public void updateUserLoginInfo(String userId, String device, String loginChannel) {
        clientLoginUserMemberFeign.updateUserLoginInfo(userId, device, loginChannel);
    }

    @Override
    public void recordClientLoginFail(String userId) {
        recordClientLoginFail(userId, "PASSWORD");
    }

    @Override
    public void recordClientLoginFail(String userId, String loginChannel) {
        clientLoginUserMemberFeign.recordClientLoginFail(userId, loginChannel);
    }

    @Override
    public void recordClientSessionEvent(String userId, String actionType) {
        clientLoginUserMemberFeign.recordClientSessionEvent(userId, actionType);
    }

    @Override
    public SaBaseLoginUser createUserWithPhone(String phone) {
        return null;
    }

    @Override
    public SaBaseClientLoginUser createClientUserWithPhone(String phone) {
        return restore(clientLoginUserMemberFeign.createClientUserWithPhone(phone));
    }

    @Override
    public SaBaseClientLoginUser createClientUserForWx(String unionId) {
        return restore(clientLoginUserMemberFeign.createClientUserForWx(unionId));
    }

    @Override
    public void applyClientWxProfile(String userId, String nickname, String avatar, String phone) {
        ClientWxProfileParam param = new ClientWxProfileParam();
        param.setUserId(userId);
        param.setNickname(nickname);
        param.setAvatar(avatar);
        param.setPhone(phone);
        clientLoginUserMemberFeign.applyClientWxProfile(param);
    }

    @Override
    public SaBaseLoginUser createUserWithEmail(String email) {
        return null;
    }

    @Override
    public SaBaseClientLoginUser createClientUserWithEmail(String email) {
        return restore(clientLoginUserMemberFeign.createClientUserWithEmail(email));
    }

    @Override
    public void doRegister(String account, String password) {
        clientLoginUserMemberFeign.doRegister(account, password, null);
    }

    @Override
    public void doRegister(String account, String password, String parentUserId) {
        clientLoginUserMemberFeign.doRegister(account, password, parentUserId);
    }

    @Override
    public void restoreCancelledClientUser(String userId) {
        clientLoginUserMemberFeign.restoreCancelledClientUser(userId);
    }

    @Override
    public void refreshUserDataScope(String userId, List<SaBaseLoginUser.DataScope> dataScopeList) {
        // C端用户无数据范围，无需刷新预计算表
    }

    @Override
    public void refreshOnlineUserPermission(String userId) {
        // C端用户暂无数据权限机制，无需刷新
    }

    private static SaBaseClientLoginUser restore(ClientLoginUserFeignDto dto) {
        return dto == null ? null : dto.restore();
    }

    @SuppressWarnings("unchecked")
    private static List<JSONObject> parseJsonList(String feignResp) {
        if (StrUtil.isBlank(feignResp) || "null".equalsIgnoreCase(feignResp.trim())) {
            return CollectionUtil.newArrayList();
        }
        return (List<JSONObject>) JSONUtil.toBean(feignResp, List.class);
    }
}
