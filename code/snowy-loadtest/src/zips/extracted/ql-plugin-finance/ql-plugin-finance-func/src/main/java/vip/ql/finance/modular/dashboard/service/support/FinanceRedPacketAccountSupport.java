/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.signin.api.support.LotteryCreditSupport;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * 体验签到红包按发包账户拆成余额、补贴券、佣金。
 */
public final class FinanceRedPacketAccountSupport {

    public static final String LABEL_BALANCE = "进入余额";
    public static final String LABEL_SUBSIDY = "进入补贴券";
    public static final String LABEL_COMMISSION = "进入佣金";

    private FinanceRedPacketAccountSupport() {
    }

    /** 空白快照按余额。只认发包时写下的账户，不在统计时重算身份。 */
    public static String accountOf(MemberFirstOrderSign sign) {
        if (sign == null) {
            return LotteryCreditSupport.BALANCE;
        }
        String raw = StrUtil.blankToDefault(sign.getActualAccount(), sign.getLotteryAccount());
        String dest = StrUtil.blankToDefault(StrUtil.trim(raw), LotteryCreditSupport.BALANCE)
                .toUpperCase(Locale.ROOT);
        if (LotteryCreditSupport.SUBSIDY.equals(dest) || LotteryCreditSupport.COMMISSION.equals(dest)) {
            return dest;
        }
        return LotteryCreditSupport.BALANCE;
    }

    public static String labelOf(String account) {
        return switch (accountOfCode(account)) {
            case LotteryCreditSupport.SUBSIDY -> LABEL_SUBSIDY;
            case LotteryCreditSupport.COMMISSION -> LABEL_COMMISSION;
            default -> LABEL_BALANCE;
        };
    }

    public static BigDecimal sum(List<MemberFirstOrderSign> signs, String account) {
        BigDecimal total = BigDecimal.ZERO;
        String expected = accountOfCode(account);
        if (signs == null) {
            return total;
        }
        for (MemberFirstOrderSign sign : signs) {
            if (sign == null || !expected.equals(accountOf(sign))) {
                continue;
            }
            total = total.add(LotteryCreditSupport.nz(sign.getTotalBalanceAmount()));
        }
        return total;
    }

    public static BigDecimal total(List<MemberFirstOrderSign> signs) {
        return sum(signs, LotteryCreditSupport.BALANCE)
                .add(sum(signs, LotteryCreditSupport.SUBSIDY))
                .add(sum(signs, LotteryCreditSupport.COMMISSION));
    }

    private static String accountOfCode(String account) {
        String dest = StrUtil.blankToDefault(StrUtil.trim(account), LotteryCreditSupport.BALANCE)
                .toUpperCase(Locale.ROOT);
        if (LotteryCreditSupport.SUBSIDY.equals(dest) || LotteryCreditSupport.COMMISSION.equals(dest)) {
            return dest;
        }
        return LotteryCreditSupport.BALANCE;
    }
}
