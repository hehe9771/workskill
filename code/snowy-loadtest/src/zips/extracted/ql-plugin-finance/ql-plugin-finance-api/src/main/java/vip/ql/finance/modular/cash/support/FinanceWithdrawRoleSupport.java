/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.finance.modular.cash.param.FinanceWithdrawRuleSaveParam;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 提现规则里哪些身份可以提现。未显式关闭的角色保持可提现。
 */
public final class FinanceWithdrawRoleSupport {

    /** 未配置或匹配不到角色规则时的默认提现手续费率（百分比数值，6 表示 6%）。 */
    public static final BigDecimal DEFAULT_SERVICE_RATE = new BigDecimal("6");

    private FinanceWithdrawRoleSupport() {
    }

    public static boolean allowed(FinanceWithdrawRuleSaveParam.RuleItem rule) {
        return rule != null && !Boolean.FALSE.equals(rule.getWithdrawAllowed());
    }

    public static List<String> allowedRoleCodes(List<FinanceWithdrawRuleSaveParam.RuleItem> rules) {
        List<String> codes = new ArrayList<>();
        if (rules == null) {
            return codes;
        }
        for (FinanceWithdrawRuleSaveParam.RuleItem rule : rules) {
            if (!allowed(rule) || StrUtil.isBlank(rule.getRoleCode()) || codes.contains(rule.getRoleCode())) {
                continue;
            }
            codes.add(rule.getRoleCode());
        }
        return codes;
    }
}
