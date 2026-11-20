/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.util;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.common.enums.SysBuildInEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.util.CommonServletUtil;

import java.util.List;

/**
 * B端登录用户工具类
 *
 * @author xuyuxiang
 **/
public class StpLoginUserUtil {

    /**
     * 获取当前B端登录用户
     *
     * @author xuyuxiang
     * @date 2026/7/28 11:18
     **/
    public static SaBaseLoginUser getLoginUser() {
        try {
            return (SaBaseLoginUser) StpUtil.getTokenSession().get("loginUser");
        } catch (Throwable t) {
            // Redis 反序列化缺类等会抛 Error，避免冒泡成网关 ClassCastException
            throw new CommonException("登录用户缓存读取失败: " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    /**
     * 获取当前B端登录用户的当前请求接口的数据范围
     * 返回null表示SCOPE_ALL（全部数据权限，无需过滤）
     * 返回空列表表示无数据权限（需限制）
     * 返回非空列表表示按机构ID过滤
     *
     * @author xuyuxiang
     * @date 2026/7/15 14:06
     **/
    public static List<String> getLoginUserDataScope() {
        SaBaseLoginUser loginUser = getLoginUser();
        if (loginUser == null && StpUtil.isLogin()) {
            loginUser = StpLoginUserHelper.resolveLoginUser(StpUtil.getLoginId());
        }
        if (loginUser == null || loginUser.getDataScopeList() == null) {
            // Token 有效但 TokenSession 未缓存 loginUser 时（如跨服务首次请求），视为全部数据权限
            return null;
        }
        // 超管拥有全部数据权限，避免未登记 API 因空列表被业务层判定为“无权限”
        if (ObjectUtil.isNotEmpty(loginUser.getRoleCodeList())
                && CollectionUtil.contains(loginUser.getRoleCodeList(), SysBuildInEnum.BUILD_IN_ROLE_CODE.getValue())) {
            return null;
        }
        List<String> resultList = CollectionUtil.newArrayList();
        String servletPath = CommonServletUtil.getRequest().getServletPath();
        for (SaBaseLoginUser.DataScope dataScope : loginUser.getDataScopeList()) {
            if (dataScope.getApiUrl().equals(servletPath)) {
                if (dataScope.isScopeAll()) {
                    // SCOPE_ALL：返回null表示全部数据权限，无需过滤
                    return null;
                }
                resultList.addAll(dataScope.getDataScope());
            }
        }
        return resultList;
    }
}
