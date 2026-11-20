/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.support;

import vip.ql.signin.api.result.SignInRules;

/**
 * 一键签到可见性与连抽次数。
 *
 * @author lyq
 */
public final class SignInOneClickSupport {

    public static final String OVERRIDE_ALLOW = "ALLOW";
    public static final String OVERRIDE_DENY = "DENY";

    private SignInOneClickSupport() {}

    public static boolean show(String identity, SignInRules rules, String override) {
        if (OVERRIDE_DENY.equals(override)) {
            return false;
        }
        if (OVERRIDE_ALLOW.equals(override)) {
            return true;
        }
        if (rules == null) {
            return false;
        }
        if ("STATION".equals(identity)) {
            return Boolean.TRUE.equals(rules.getOneClickStation());
        }
        if ("PROMOTER".equals(identity)) {
            return Boolean.TRUE.equals(rules.getOneClickPromoter());
        }
        return Boolean.TRUE.equals(rules.getOneClickMember());
    }

    public static int drawCount(boolean useToday, int batch, int todayRemaining) {
        if (useToday) {
            return todayRemaining;
        }
        return Math.min(batch, todayRemaining);
    }
}
