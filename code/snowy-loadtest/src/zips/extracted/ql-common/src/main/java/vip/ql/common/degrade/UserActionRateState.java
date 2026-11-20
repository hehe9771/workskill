/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.degrade;

import cn.hutool.core.util.StrUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 单个用户在一个场景下的限流记忆。一行一个字段，IP 里可以有冒号。
 */
public class UserActionRateState {

    private String lastIp;

    private long lastSeenMillis;

    private long openSecond = Long.MIN_VALUE;

    private int openSecondCount;

    private String openSecondIp;

    private long hotStreakEndSecond = Long.MIN_VALUE;

    private int hotStreakLength;

    private String hotStreakIp;

    private long penaltyUntilMillis;

    private String penaltyMessage;

    private final List<Long> recentMillis = new ArrayList<>();

    public String getLastIp() {
        return lastIp;
    }

    public void setLastIp(String lastIp) {
        this.lastIp = lastIp;
    }

    public long getLastSeenMillis() {
        return lastSeenMillis;
    }

    public void setLastSeenMillis(long lastSeenMillis) {
        this.lastSeenMillis = lastSeenMillis;
    }

    public long getOpenSecond() {
        return openSecond;
    }

    public void setOpenSecond(long openSecond) {
        this.openSecond = openSecond;
    }

    public int getOpenSecondCount() {
        return openSecondCount;
    }

    public void setOpenSecondCount(int openSecondCount) {
        this.openSecondCount = openSecondCount;
    }

    public String getOpenSecondIp() {
        return openSecondIp;
    }

    public void setOpenSecondIp(String openSecondIp) {
        this.openSecondIp = openSecondIp;
    }

    public long getHotStreakEndSecond() {
        return hotStreakEndSecond;
    }

    public void setHotStreakEndSecond(long hotStreakEndSecond) {
        this.hotStreakEndSecond = hotStreakEndSecond;
    }

    public int getHotStreakLength() {
        return hotStreakLength;
    }

    public void setHotStreakLength(int hotStreakLength) {
        this.hotStreakLength = hotStreakLength;
    }

    public String getHotStreakIp() {
        return hotStreakIp;
    }

    public void setHotStreakIp(String hotStreakIp) {
        this.hotStreakIp = hotStreakIp;
    }

    public long getPenaltyUntilMillis() {
        return penaltyUntilMillis;
    }

    public void setPenaltyUntilMillis(long penaltyUntilMillis) {
        this.penaltyUntilMillis = penaltyUntilMillis;
    }

    public String getPenaltyMessage() {
        return penaltyMessage;
    }

    public void setPenaltyMessage(String penaltyMessage) {
        this.penaltyMessage = penaltyMessage;
    }

    public List<Long> getRecentMillis() {
        return recentMillis;
    }

    public String encode() {
        StringBuilder recent = new StringBuilder();
        for (int i = 0; i < recentMillis.size(); i++) {
            if (i > 0) {
                recent.append(',');
            }
            recent.append(recentMillis.get(i));
        }
        return String.join("\n",
                StrUtil.nullToEmpty(lastIp),
                Long.toString(lastSeenMillis),
                Long.toString(openSecond),
                Integer.toString(openSecondCount),
                StrUtil.nullToEmpty(openSecondIp),
                Long.toString(hotStreakEndSecond),
                Integer.toString(hotStreakLength),
                StrUtil.nullToEmpty(hotStreakIp),
                Long.toString(penaltyUntilMillis),
                StrUtil.nullToEmpty(penaltyMessage),
                recent.toString());
    }

    public static UserActionRateState decode(String raw) {
        UserActionRateState state = new UserActionRateState();
        if (StrUtil.isBlank(raw)) {
            return state;
        }
        String[] lines = raw.split("\n", -1);
        if (lines.length < 11) {
            return state;
        }
        try {
            state.lastIp = emptyToNull(lines[0]);
            state.lastSeenMillis = Long.parseLong(lines[1]);
            state.openSecond = Long.parseLong(lines[2]);
            state.openSecondCount = Integer.parseInt(lines[3]);
            state.openSecondIp = emptyToNull(lines[4]);
            state.hotStreakEndSecond = Long.parseLong(lines[5]);
            state.hotStreakLength = Integer.parseInt(lines[6]);
            state.hotStreakIp = emptyToNull(lines[7]);
            state.penaltyUntilMillis = Long.parseLong(lines[8]);
            state.penaltyMessage = emptyToNull(lines[9]);
            if (StrUtil.isNotBlank(lines[10])) {
                for (String part : lines[10].split(",")) {
                    state.recentMillis.add(Long.parseLong(part));
                }
            }
            return state;
        } catch (NumberFormatException ex) {
            return new UserActionRateState();
        }
    }

    private static String emptyToNull(String value) {
        return StrUtil.isEmpty(value) ? null : value;
    }
}
