/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.util;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.jwt.StpLogicJwtForMixin;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.session.SaTerminalInfo;
import cn.dev33.satoken.stp.parameter.SaLogoutParameter;
import cn.dev33.satoken.stp.parameter.enums.SaLogoutMode;
import cn.dev33.satoken.util.SaFoxUtil;

import java.util.List;

/**
 * Mixin 对 null token 会抛「jwt 字符串不可为空」，对空串则落到 Hutool「jwt字符串不能为空」。
 * 请求头带空 token、登录页 isLogin、登录监听里读 extra 都会踩中。空白 token 视为未登录。
 *
 * @author lyq
 */
public class QlStpLogicJwtMixin extends StpLogicJwtForMixin {

    private static final String LOGOUT_KEY = "ql:jwt:logout:";

    public QlStpLogicJwtMixin(String loginType) {
        super(loginType);
    }

    @Override
    public String getLoginIdNotHandle(String tokenValue) {
        if (SaFoxUtil.isEmpty(tokenValue) || tokenValue.isBlank()) {
            return null;
        }
        if (isBlacklisted(tokenValue)) {
            return null;
        }
        return super.getLoginIdNotHandle(tokenValue);
    }

    /**
     * 登录发生在 active-timeout 关闭的服务上时，不会写入 last-active。
     * 另一个服务若开着空闲冻结，会把缺失记录当成已冻结，授权登录后第一下订单接口就把人踢下线。
     * 没有活动记录时从现在开始计时。
     */
    @Override
    public void checkActiveTimeout(String tokenValue) {
        if (SaFoxUtil.isEmpty(tokenValue) || tokenValue.isBlank()) {
            return;
        }
        if (getTokenLastActiveTime(tokenValue) == SaTokenDao.NOT_VALUE_EXPIRE) {
            updateLastActiveToNow(tokenValue);
            return;
        }
        super.checkActiveTimeout(tokenValue);
    }

    /**
     * Mixin 的无参 logout() 只清 Cookie，不走 logoutByTokenValue。
     * doLogout 走的就是这条路径，不先拉黑的话 JWT 到期前仍然有效。
     */
    @Override
    public void logout() {
        String tokenValue = getTokenValue();
        if (!SaFoxUtil.isEmpty(tokenValue) && !tokenValue.isBlank()) {
            logoutByTokenValue(tokenValue);
        }
        super.logout();
    }

    /**
     * Sa-Token 1.44 的 Mixin 把 logoutByTokenValue 标成 disabled，旧 JWT 退出后仍然有效。
     * 这里不调用父类，只把 token 写入 Redis 黑名单，直到 JWT 自己过期。
     */
    @Override
    public void logoutByTokenValue(String tokenValue, SaLogoutParameter logoutParameter) {
        blacklist(tokenValue);
    }

    /**
     * Sa-Token 1.44 的 Mixin 把「按账号注销」标成 disabled，管理端改密码、禁用用户、
     * 会话监控强退等调用 StpUtil.logout(id) 的地方会抛 ApiDisabledException("this api is disabled")。
     * 这里不调用父类，按既有黑名单方案补齐：把该账号名下每个在线 token 拉黑，再复用基类清理会话记录。
     */
    @Override
    public void _logout(Object id, SaLogoutParameter logoutParameter) {
        SaSession session = getSessionByLoginId(id, false);
        if (session == null) {
            return;
        }
        List<SaTerminalInfo> terminalList = session.terminalListCopy();
        for (SaTerminalInfo terminal : terminalList) {
            if (SaFoxUtil.isNotEmpty(logoutParameter.getDeviceType())
                    && !logoutParameter.getDeviceType().equals(terminal.getDeviceType())) {
                continue;
            }
            if (SaFoxUtil.isNotEmpty(logoutParameter.getDeviceId())
                    && !logoutParameter.getDeviceId().equals(terminal.getDeviceId())) {
                continue;
            }
            blacklist(terminal.getTokenValue());
            _removeTerminal(session, terminal, logoutParameter);
        }
        if (logoutParameter.getMode() != SaLogoutMode.REPLACED) {
            session.logoutByTerminalCountToZero();
        }
    }

    @Override
    public Object getExtra(String key) {
        String tokenValue = getTokenValue();
        if (SaFoxUtil.isEmpty(tokenValue) || tokenValue.isBlank()) {
            return null;
        }
        return super.getExtra(key);
    }

    @Override
    public Object getExtra(String tokenValue, String key) {
        if (SaFoxUtil.isEmpty(tokenValue) || tokenValue.isBlank()) {
            return null;
        }
        return super.getExtra(tokenValue, key);
    }

    @Override
    public long getTokenTimeout(String tokenValue) {
        if (SaFoxUtil.isEmpty(tokenValue) || tokenValue.isBlank()) {
            return -2;
        }
        return super.getTokenTimeout(tokenValue);
    }

    private void blacklist(String tokenValue) {
        if (SaFoxUtil.isEmpty(tokenValue) || tokenValue.isBlank()) {
            return;
        }
        long timeout;
        try {
            timeout = getTokenTimeout(tokenValue);
        } catch (RuntimeException ex) {
            timeout = getConfigOrGlobal().getTimeout();
        }
        if (timeout == 0 || timeout == -2) {
            return;
        }
        if (timeout < 0) {
            timeout = getConfigOrGlobal().getTimeout();
            if (timeout <= 0) {
                timeout = 60L * 60 * 24 * 30;
            }
        }
        SaManager.getSaTokenDao().set(LOGOUT_KEY + tokenValue, "1", timeout);
    }

    private boolean isBlacklisted(String tokenValue) {
        try {
            String mark = SaManager.getSaTokenDao().get(LOGOUT_KEY + tokenValue);
            return mark != null && !mark.isBlank();
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
