/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.collection.CollUtil;

import java.util.List;

/**
 * 首次签到规则校验
 *
 * @author lyq
 */
public final class FirstSignRuleValidator {

    public record Row(int seq, Integer signTimes, Integer subsidyRatio, String lotteryAccount, String fallbackAccount,
                      Integer voucherRatio, Integer dailySignTimes) {
        public Row(int seq, Integer signTimes, Integer subsidyRatio, String lotteryAccount, String fallbackAccount) {
            this(seq, signTimes, subsidyRatio, lotteryAccount, fallbackAccount, null, null);
        }

        public Row(int seq, Integer signTimes, Integer subsidyRatio, String lotteryAccount, String fallbackAccount,
                   Integer voucherRatio) {
            this(seq, signTimes, subsidyRatio, lotteryAccount, fallbackAccount, voucherRatio, null);
        }
    }

    public static int normalizeDailySignTimes(Integer daily) {
        return daily == null || daily < 1 ? 1 : daily;
    }

    private FirstSignRuleValidator() {}

    public static void validate(boolean unified, int experienceTimes, List<Row> rows) {
        if (experienceTimes < 1) {
            throw new IllegalArgumentException("体验次数须大于0");
        }
        if (CollUtil.isEmpty(rows)) {
            throw new IllegalArgumentException("请配置签到规则");
        }
        if (unified) {
            if (rows.size() != 1) {
                throw new IllegalArgumentException("统一规则只能有一条签到配置");
            }
        } else if (rows.size() != experienceTimes) {
            throw new IllegalArgumentException("非统一规则行数须等于体验次数");
        }
        for (Row row : rows) {
            if (row.signTimes() == null || row.signTimes() < 1) {
                throw new IllegalArgumentException("签到次数须大于0");
            }
            int daily = normalizeDailySignTimes(row.dailySignTimes());
            if (daily > row.signTimes()) {
                throw new IllegalArgumentException("每日签到次数不能大于签到次数");
            }
            if (row.subsidyRatio() == null || row.subsidyRatio() < 0 || row.subsidyRatio() > 100) {
                throw new IllegalArgumentException("补贴比例须为0到100");
            }
            if (row.voucherRatio() != null && (row.voucherRatio() < 0 || row.voucherRatio() > 100)) {
                throw new IllegalArgumentException("复购券比例须为0到100");
            }
        }
    }
}
