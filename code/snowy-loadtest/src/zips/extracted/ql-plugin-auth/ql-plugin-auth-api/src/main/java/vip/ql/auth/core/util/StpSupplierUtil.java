/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.util;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import lombok.Getter;

/**
 * 供应商门户 Sa-Token 工具（账号类型 SUPPLIER）
 *
 * @author lyq
 */
public final class StpSupplierUtil {

    public static final String TYPE = "SUPPLIER";

    public static final String SESSION_LOGIN_USER = "supplierLoginUser";

    @Getter
    private static StpLogic stpLogic = SaJwtStpLogicFactory.mixin(TYPE, null);

    private StpSupplierUtil() {
    }

    public static void setStpLogic(StpLogic newStpLogic) {
        stpLogic = newStpLogic;
        SaManager.putStpLogic(newStpLogic);
    }

    public static void login(Object loginId, SaLoginParameter loginParameter) {
        stpLogic.login(loginId, loginParameter);
    }

    public static void logout() {
        stpLogic.logout();
    }

    public static void checkLogin() {
        stpLogic.checkLogin();
    }

    public static boolean isLogin() {
        return stpLogic.isLogin();
    }

    public static String getLoginIdAsString() {
        return stpLogic.getLoginIdAsString();
    }

    public static SaTokenInfo getTokenInfo() {
        return stpLogic.getTokenInfo();
    }

    public static SaSession getTokenSession() {
        return stpLogic.getTokenSession();
    }

    public static void renewTimeout(long timeout) {
        stpLogic.renewTimeout(timeout);
    }
}
