/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.support;

import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.cash.param.FinanceWithdrawRuleSaveParam;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceWithdrawRoleSupportTest {

    @Test
    void closedRoleIsOmittedFromTheAllowList() {
        FinanceWithdrawRuleSaveParam.RuleItem open = rule("WAREHOUSE_CENTER", null);
        FinanceWithdrawRuleSaveParam.RuleItem closed = rule("PROMOTER", Boolean.FALSE);
        assertTrue(FinanceWithdrawRoleSupport.allowed(open));
        assertFalse(FinanceWithdrawRoleSupport.allowed(closed));
        assertEquals(List.of("WAREHOUSE_CENTER"), FinanceWithdrawRoleSupport.allowedRoleCodes(List.of(open, closed)));
    }

    private static FinanceWithdrawRuleSaveParam.RuleItem rule(String code, Boolean allowed) {
        FinanceWithdrawRuleSaveParam.RuleItem item = new FinanceWithdrawRuleSaveParam.RuleItem();
        item.setRoleCode(code);
        item.setWithdrawAllowed(allowed);
        return item;
    }
}
