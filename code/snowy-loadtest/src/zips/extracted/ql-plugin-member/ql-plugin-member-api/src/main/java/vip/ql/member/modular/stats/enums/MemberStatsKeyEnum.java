/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.stats.enums;

/**
 * 会员统计指标键
 */
public final class MemberStatsKeyEnum {

    /** 当前注册用户总数（CLIENT_USER 未删除） */
    public static final String REGISTERED_USER_COUNT = "REGISTERED_USER_COUNT";

    /** 每日注册用户数前缀，完整键格式：REGISTERED_USER_DAILY_yyyyMMdd */
    public static final String REGISTERED_USER_DAILY_PREFIX = "REGISTERED_USER_DAILY_";

    public static final String USER_VALUE_DIAMOND_MIN_CENTS = "USER_VALUE_DIAMOND_MIN_CENTS";
    public static final String USER_VALUE_GOLD_MIN_CENTS = "USER_VALUE_GOLD_MIN_CENTS";
    public static final String USER_VALUE_SILVER_MIN_CENTS = "USER_VALUE_SILVER_MIN_CENTS";
    public static final String USER_ACTIVITY_ACTIVE_MAX_DAYS = "USER_ACTIVITY_ACTIVE_MAX_DAYS";
    public static final String USER_ACTIVITY_DORMANT_MIN_DAYS = "USER_ACTIVITY_DORMANT_MIN_DAYS";
    public static final String USER_ACTIVITY_DORMANT_MAX_DAYS = "USER_ACTIVITY_DORMANT_MAX_DAYS";
    public static final String USER_ACTIVITY_LOST_MIN_DAYS = "USER_ACTIVITY_LOST_MIN_DAYS";

    private MemberStatsKeyEnum() {
    }
}
