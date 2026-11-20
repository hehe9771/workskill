/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting;

import vip.ql.common.exception.CommonException;

/**
 * 报名单支付确认和关单释放的状态规则。纯规则，不访问数据库。
 */
public final class MeetingSignupStateRules {

    private MeetingSignupStateRules() {
    }

    /** 待支付改为已报名。已经是已报名则原样返回。已关闭不能再确认。 */
    public static String confirm(String status) {
        if ("PENDING_PAY".equals(status) || "CONFIRMED".equals(status)) {
            return "CONFIRMED";
        }
        if ("CLOSED".equals(status)) {
            throw new CommonException("报名已关闭，不能确认");
        }
        throw new CommonException("报名状态不可确认");
    }

    /**
     * 这次应回减的人数。已关闭返回 0，避免关单重入再减占用人数。
     * 其它状态返回本次实际删掉的占座行数。
     */
    public static int releaseCount(String status, int deleted) {
        if ("CLOSED".equals(status)) {
            return 0;
        }
        return deleted;
    }
}
