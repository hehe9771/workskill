/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;

import java.util.List;
import java.util.Locale;

/**
 * 签到抽奖账户：校验三区并给出展示文案。
 *
 * @author lyq
 */
public final class SignInAccountSupport {

    public static final List<String> ACCOUNTS = List.of("BALANCE", "COMMISSION", "SUBSIDY");

    private SignInAccountSupport() {}

    public static String requireAccount(String account) {
        if (StrUtil.isBlank(account)) {
            throw new CommonException("请选择抽奖账户");
        }
        String dest = account.trim().toUpperCase(Locale.ROOT);
        if (!ACCOUNTS.contains(dest)) {
            throw new CommonException("抽奖账户不正确");
        }
        return dest;
    }

    public static String labelOf(String account) {
        return switch (account) {
            case "COMMISSION" -> "佣金";
            case "SUBSIDY" -> "补贴券";
            default -> "余额";
        };
    }
}
