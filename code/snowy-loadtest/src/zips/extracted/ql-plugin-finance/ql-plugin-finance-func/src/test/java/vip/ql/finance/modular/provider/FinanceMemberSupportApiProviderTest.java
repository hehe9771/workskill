/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.provider;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FinanceMemberSupportApiProviderTest {

    @Test
    void getTransferFeeRulesDelegates() {
        FinanceRuleConfigService financeRuleConfigService = mock(FinanceRuleConfigService.class);
        FinanceTransferFeeRulesResult expected = new FinanceTransferFeeRulesResult();
        when(financeRuleConfigService.getTransferFeeRules()).thenReturn(expected);
        FinanceMemberSupportApiProvider provider = new FinanceMemberSupportApiProvider();
        ReflectionTestUtils.setField(provider, "financeRuleConfigService", financeRuleConfigService);
        assertSame(expected, provider.getTransferFeeRules());
    }
}
