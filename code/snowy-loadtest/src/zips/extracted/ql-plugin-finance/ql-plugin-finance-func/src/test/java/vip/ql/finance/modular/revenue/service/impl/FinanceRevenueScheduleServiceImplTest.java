package vip.ql.finance.modular.revenue.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.finance.modular.revenue.enums.FinanceRevenueTypeEnum;
import vip.ql.finance.modular.rule.result.FinanceRevenueRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceRevenueScheduleServiceImplTest {

    @Mock
    private FinanceRuleConfigService financeRuleConfigService;

    private FinanceRevenueScheduleServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FinanceRevenueScheduleServiceImpl();
        ReflectionTestUtils.setField(service, "financeRuleConfigService", financeRuleConfigService);
        FinanceRevenueRulesResult rules = new FinanceRevenueRulesResult();
        rules.setShopOrderDays(7);
        rules.setDeliveryOrderDays(3);
        rules.setBusinessOrderDays(5);
        rules.setPromotionCommissionDays(7);
        rules.setDeliveryFeeDays(1);
        when(financeRuleConfigService.getRevenueRules()).thenReturn(rules);
    }

    @Test
    void usesIndependentCoolingPeriodForEveryRevenueType() {
        Date base = new Date(1_700_000_000_000L);
        assertDays(base, FinanceRevenueTypeEnum.SHOP_ORDER, 7);
        assertDays(base, FinanceRevenueTypeEnum.DELIVERY_ORDER, 3);
        assertDays(base, FinanceRevenueTypeEnum.BUSINESS_ORDER, 5);
        assertDays(base, FinanceRevenueTypeEnum.PROMOTION_COMMISSION, 7);
        assertDays(base, FinanceRevenueTypeEnum.DELIVERY_FEE, 1);
    }

    private void assertDays(Date base, FinanceRevenueTypeEnum type, int days) {
        Date settleAt = service.calculateSettleAt(type.getValue(), base);
        assertEquals(days * 24L * 60 * 60 * 1000, settleAt.getTime() - base.getTime());
    }
}
