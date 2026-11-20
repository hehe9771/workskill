/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.member.modular.user.util.LotteryAccountResolver;

import java.util.Locale;
import java.util.Set;

/**
 * 首次抽奖Account校验
 *
 * @author lyq
 */
public final class FirstLotteryAccountValidator {

    private static final Set<String> ACCOUNT_CODES = Set.of(
            LotteryAccountResolver.BALANCE,
            LotteryAccountResolver.SUBSIDY,
            LotteryAccountResolver.COMMISSION);

    private FirstLotteryAccountValidator() {}

    public static void validate(boolean redPacketOn, String provider, String leader, String member) {
        if (!redPacketOn) {
            return;
        }
        requireAccount(provider);
        requireAccount(leader);
        requireAccount(member);
        validateAccount(provider);
        validateAccount(leader);
        validateAccount(member);
    }

    private static void requireAccount(String account) {
        if (StrUtil.isBlank(account)) {
            throw new IllegalArgumentException("请选择首单红包入账账户");
        }
    }

    private static void validateAccount(String account) {
        if (!ACCOUNT_CODES.contains(normalize(account))) {
            throw new IllegalArgumentException("首单红包入账账户只能选择余额、补贴或佣金");
        }
    }

    private static String normalize(String account) {
        return StrUtil.blankToDefault(account, "").trim().toUpperCase(Locale.ROOT);
    }
}
