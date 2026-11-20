/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.degrade;

import cn.hutool.core.util.StrUtil;

/**
 * 签到、提现、登录的用户维度限流。返回 null 表示放行，否则是直接回给用户的提示。
 * 调用方按用户串行执行，本类不自己加锁。
 */
public final class UserActionRatePolicy {

    public static final String LATER_MESSAGE = "请90秒后再试";

    public static final String BUSY_MESSAGE = "业务繁忙，90秒后再试";

    public enum Kind {
        SIGN_IN,
        WITHDRAW,
        LOGIN
    }

    private UserActionRatePolicy() {
    }

    /**
     * @return 拒绝文案；放行时返回 null，并把这次访问记进 state
     */
    public static String inspect(UserActionRateState state, Kind kind, String ip, long nowMillis,
                                 QlDegradeProperties properties) {
        if (state.getPenaltyUntilMillis() > nowMillis) {
            return StrUtil.blankToDefault(state.getPenaltyMessage(), LATER_MESSAGE);
        }
        String safeIp = StrUtil.blankToDefault(ip, "unknown");
        long lockMillis = Math.max(0, properties.getUserActionLockSeconds()) * 1000L;
        if (kind == Kind.SIGN_IN || kind == Kind.LOGIN) {
            long switchWindow = Math.max(0, properties.getUserIpSwitchWindowSeconds()) * 1000L;
            if (StrUtil.isNotBlank(state.getLastIp())
                    && !state.getLastIp().equals(safeIp)
                    && nowMillis - state.getLastSeenMillis() < switchWindow) {
                return penalize(state, safeIp, nowMillis, lockMillis, LATER_MESSAGE);
            }
        }
        if (kind == Kind.WITHDRAW || kind == Kind.LOGIN) {
            long windowMillis = Math.max(0, kind == Kind.LOGIN
                    ? properties.getLoginRepeatWindowSeconds()
                    : properties.getWithdrawRepeatWindowSeconds()) * 1000L;
            // 登录允许窗口内多次尝试（默认5次），提现保持第二次提交即锁定
            int maxTimes = Math.max(1, kind == Kind.LOGIN
                    ? properties.getLoginRepeatWindowMaxTimes() : 1);
            state.getRecentMillis().removeIf(seen -> nowMillis - seen >= windowMillis);
            state.getRecentMillis().add(nowMillis);
            if (windowMillis > 0 && state.getRecentMillis().size() > maxTimes) {
                return penalize(state, safeIp, nowMillis, lockMillis, BUSY_MESSAGE);
            }
        }
        if (kind == Kind.SIGN_IN) {
            String burst = inspectSameIpBurst(state, safeIp, nowMillis, lockMillis, properties);
            if (burst != null) {
                return burst;
            }
        }
        state.setLastIp(safeIp);
        state.setLastSeenMillis(nowMillis);
        return null;
    }

    /**
     * 同一用户、同一 IP，某一秒超过上限记为热秒。连续热秒达到配置后锁定。
     */
    private static String inspectSameIpBurst(UserActionRateState state, String ip, long nowMillis,
                                             long lockMillis, QlDegradeProperties properties) {
        int maxPerSecond = properties.getSignInSameIpMaxPerSecond();
        int consecutive = properties.getSignInSameIpConsecutiveSeconds();
        if (maxPerSecond <= 0 || consecutive <= 0 || lockMillis <= 0) {
            return null;
        }
        long second = nowMillis / 1000L;
        if (state.getOpenSecond() != second || !ip.equals(state.getOpenSecondIp())) {
            state.setOpenSecond(second);
            state.setOpenSecondIp(ip);
            state.setOpenSecondCount(0);
        }
        state.setOpenSecondCount(state.getOpenSecondCount() + 1);
        if (state.getOpenSecondCount() <= maxPerSecond) {
            return null;
        }
        if (state.getHotStreakEndSecond() != second) {
            boolean continuous = state.getHotStreakEndSecond() == second - 1 && ip.equals(state.getHotStreakIp());
            state.setHotStreakLength(continuous ? state.getHotStreakLength() + 1 : 1);
            state.setHotStreakEndSecond(second);
            state.setHotStreakIp(ip);
        }
        if (state.getHotStreakLength() >= consecutive) {
            return penalize(state, ip, nowMillis, lockMillis, LATER_MESSAGE);
        }
        return null;
    }

    private static String penalize(UserActionRateState state, String ip, long nowMillis,
                                   long lockMillis, String message) {
        state.setLastIp(ip);
        state.setLastSeenMillis(nowMillis);
        state.setPenaltyUntilMillis(nowMillis + lockMillis);
        state.setPenaltyMessage(message);
        return message;
    }
}
