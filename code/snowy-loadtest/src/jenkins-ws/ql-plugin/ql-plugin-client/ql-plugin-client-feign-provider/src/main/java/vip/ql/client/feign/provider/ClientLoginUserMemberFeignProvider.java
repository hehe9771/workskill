/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.feign.provider;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.pojo.ClientLoginUser;
import vip.ql.auth.core.pojo.ClientLoginUserFeignDto;
import vip.ql.auth.core.pojo.ClientWxProfileParam;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.client.feign.ClientLoginUserMemberFeign;

import java.util.List;

/**
 * C 端登录用户 Feign 实现，挂在 ql-member-app，委托本进程 {@code clientLoginUserApi}。
 **/
@RestController
public class ClientLoginUserMemberFeignProvider implements ClientLoginUserMemberFeign {

    @Resource(name = "clientLoginUserApi")
    private SaBaseLoginUserApi loginUserApi;

    @Override
    public ClientLoginUserFeignDto getClientUserById(String id) {
        return ClientLoginUserFeignDto.of(toClientLoginUser(loginUserApi.getClientUserById(id)));
    }

    @Override
    public ClientLoginUserFeignDto getClientUserByAccount(String account) {
        return ClientLoginUserFeignDto.of(toClientLoginUser(loginUserApi.getClientUserByAccount(account)));
    }

    @Override
    public ClientLoginUserFeignDto getClientUserByPhone(String phone) {
        return ClientLoginUserFeignDto.of(toClientLoginUser(loginUserApi.getClientUserByPhone(phone)));
    }

    @Override
    public ClientLoginUserFeignDto getClientUserByEmail(String email) {
        return ClientLoginUserFeignDto.of(toClientLoginUser(loginUserApi.getClientUserByEmail(email)));
    }

    @Override
    public String listUserByUserIdList(List<String> userIdList) {
        return toJson(loginUserApi.listUserByUserIdList(userIdList));
    }

    @Override
    public String getRoleListByUserId(String userId) {
        return toJson(loginUserApi.getRoleListByUserId(userId));
    }

    @Override
    public List<String> getButtonCodeListListByUserAndRoleIdList(List<String> userAndRoleIdList) {
        return loginUserApi.getButtonCodeListListByUserAndRoleIdList(userAndRoleIdList);
    }

    @Override
    public List<String> getMobileButtonCodeListListByUserIdAndRoleIdList(List<String> userAndRoleIdList) {
        return loginUserApi.getMobileButtonCodeListListByUserIdAndRoleIdList(userAndRoleIdList);
    }

    @Override
    public String getPermissionListByUserIdAndRoleIdList(List<String> userAndRoleIdList, String orgId) {
        return toJson(loginUserApi.getPermissionListByUserIdAndRoleIdList(userAndRoleIdList, orgId));
    }

    @Override
    public void updateUserLoginInfo(String userId, String device, String loginChannel) {
        loginUserApi.updateUserLoginInfo(userId, device, loginChannel);
    }

    @Override
    public void recordClientLoginFail(String userId, String loginChannel) {
        if (loginChannel == null || loginChannel.isBlank()) {
            loginUserApi.recordClientLoginFail(userId);
        } else {
            loginUserApi.recordClientLoginFail(userId, loginChannel);
        }
    }

    @Override
    public void recordClientSessionEvent(String userId, String actionType) {
        loginUserApi.recordClientSessionEvent(userId, actionType);
    }

    @Override
    public ClientLoginUserFeignDto createClientUserWithPhone(String phone) {
        return ClientLoginUserFeignDto.of(toClientLoginUser(loginUserApi.createClientUserWithPhone(phone)));
    }

    @Override
    public ClientLoginUserFeignDto createClientUserForWx(String unionId) {
        return ClientLoginUserFeignDto.of(toClientLoginUser(loginUserApi.createClientUserForWx(unionId)));
    }

    @Override
    public void applyClientWxProfile(ClientWxProfileParam param) {
        if (param == null) {
            return;
        }
        loginUserApi.applyClientWxProfile(param.getUserId(), param.getNickname(), param.getAvatar(), param.getPhone());
    }

    @Override
    public ClientLoginUserFeignDto createClientUserWithEmail(String email) {
        return ClientLoginUserFeignDto.of(toClientLoginUser(loginUserApi.createClientUserWithEmail(email)));
    }

    @Override
    public void doRegister(String account, String password, String parentUserId) {
        loginUserApi.doRegister(account, password, parentUserId);
    }

    @Override
    public void restoreCancelledClientUser(String userId) {
        loginUserApi.restoreCancelledClientUser(userId);
    }

    private static ClientLoginUser toClientLoginUser(SaBaseClientLoginUser base) {
        if (base == null) {
            return null;
        }
        if (base instanceof ClientLoginUser clientLoginUser) {
            return clientLoginUser;
        }
        return BeanUtil.copyProperties(base, ClientLoginUser.class);
    }

    private static String toJson(List<JSONObject> list) {
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return JSONUtil.toJsonStr(list);
    }
}
