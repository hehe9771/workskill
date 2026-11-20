/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.enums.SaClientTypeEnum;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.common.enums.SysBuildInEnum;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 跨微服务场景下 TokenSession 中 loginUser 可能未缓存，本工具类负责按需刷新。
 *
 * @author ql
 **/
public class StpLoginUserHelper {

    private static final ConcurrentHashMap<String, Object> REFRESH_LOCKS = new ConcurrentHashMap<>();

    private StpLoginUserHelper() {
    }

    /**
     * 解析 B 端登录用户，TokenSession 无缓存时通过 web-app 刷新在线用户权限。
     */
    public static SaBaseLoginUser resolveLoginUser(Object loginId) {
        SaBaseLoginUser loginUser = StpLoginUserUtil.getLoginUser();
        if (loginUser != null) {
            return loginUser;
        }
        if (loginId == null) {
            return null;
        }
        String userId = String.valueOf(loginId);
        Object lock = REFRESH_LOCKS.computeIfAbsent(userId, k -> new Object());
        synchronized (lock) {
            try {
                loginUser = StpLoginUserUtil.getLoginUser();
                if (loginUser != null) {
                    return loginUser;
                }
                refreshLoginUserCache(userId);
                return StpLoginUserUtil.getLoginUser();
            } finally {
                REFRESH_LOCKS.remove(userId);
            }
        }
    }

    private static void refreshLoginUserCache(String userId) {
        try {
            SaBaseLoginUserApi loginUserApi = SpringUtil.getBean(SaBaseLoginUserApi.class);
            loginUserApi.refreshOnlineUserPermission(userId);
        } catch (Exception ignored) {
            // gateway 等未装配 loginUserApi 时跳过
        }
    }

    /**
     * StpInterface 权限列表（B/C 端）
     */
    public static List<String> getPermissionList(Object loginId, String loginType) {
        if (SaClientTypeEnum.B.getValue().equals(loginType)) {
            SaBaseLoginUser loginUser = resolveLoginUser(loginId);
            if (ObjectUtil.isEmpty(loginUser)) {
                return CollectionUtil.newArrayList();
            }
            if (CollectionUtil.contains(loginUser.getRoleCodeList(), SysBuildInEnum.BUILD_IN_ROLE_CODE.getValue())) {
                return CollectionUtil.newArrayList("*");
            }
            return ObjectUtil.defaultIfNull(loginUser.getPermissionCodeList(), CollectionUtil.newArrayList());
        }
        SaBaseClientLoginUser clientLoginUser = StpClientLoginUserUtil.getClientLoginUser();
        if (ObjectUtil.isEmpty(clientLoginUser)) {
            return CollectionUtil.newArrayList();
        }
        return ObjectUtil.defaultIfNull(clientLoginUser.getPermissionCodeList(), CollectionUtil.newArrayList());
    }

    /**
     * StpInterface 角色列表（B/C 端）
     */
    public static List<String> getRoleList(Object loginId, String loginType) {
        if (SaClientTypeEnum.B.getValue().equals(loginType)) {
            SaBaseLoginUser loginUser = resolveLoginUser(loginId);
            if (loginUser == null || loginUser.getRoleCodeList() == null) {
                return CollectionUtil.newArrayList();
            }
            return loginUser.getRoleCodeList();
        }
        SaBaseClientLoginUser clientLoginUser = StpClientLoginUserUtil.getClientLoginUser();
        if (clientLoginUser == null || clientLoginUser.getRoleCodeList() == null) {
            return CollectionUtil.newArrayList();
        }
        return clientLoginUser.getRoleCodeList();
    }
}
