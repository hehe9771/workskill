/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;
import vip.ql.pay.modular.channel.dto.PayChannelQuotaTodayResult;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayQuotaDay;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.mapper.PayMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.channel.service.PayQuotaDayService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PayChannelQuotaTodayTest {

    private PayChannelConfigController controller;
    private PayQuotaDayService payQuotaDayService;
    private PayRouteRuleMapper payRouteRuleMapper;
    private PayMerchantMapper payMerchantMapper;

    @BeforeEach
    void setUp() {
        payQuotaDayService = mock(PayQuotaDayService.class);
        payRouteRuleMapper = mock(PayRouteRuleMapper.class);
        payMerchantMapper = mock(PayMerchantMapper.class);
        controller = new PayChannelConfigController();
        ReflectionTestUtils.setField(controller, "payQuotaDayService", payQuotaDayService);
        ReflectionTestUtils.setField(controller, "payRouteRuleMapper", payRouteRuleMapper);
        ReflectionTestUtils.setField(controller, "payMerchantMapper", payMerchantMapper);
    }

    @Test
    void getTodayReturnsReservedAndConfirmedForRule() {
        PayRouteRule rule = new PayRouteRule();
        rule.setId(1L);
        rule.setTenantId("");
        rule.setDailyQuota(new BigDecimal("100"));
        when(payRouteRuleMapper.selectById(1L)).thenReturn(rule);

        PayQuotaDay ledger = new PayQuotaDay();
        ledger.setReservedAmount(new BigDecimal("20.00"));
        ledger.setConfirmedAmount(new BigDecimal("30.50"));
        when(payQuotaDayService.getToday("-1", PayQuotaDayService.RULE, 1L)).thenReturn(ledger);

        CommonResult<PayChannelQuotaTodayResult> result = controller.quotaToday(1L, null);

        assertEquals(200, result.getCode());
        PayChannelQuotaTodayResult data = result.getData();
        assertEquals(new BigDecimal("20.00"), data.getRule().getReservedAmount());
        assertEquals(new BigDecimal("30.50"), data.getRule().getConfirmedAmount());
        assertEquals(new BigDecimal("100"), data.getRule().getDailyQuota());
        assertEquals("RULE", data.getRule().getScopeType());
        assertEquals(1L, data.getRule().getScopeId());
        assertNull(data.getMerchant());
    }

    @Test
    void getTodayUsesMerchantTenantAndQuota() {
        PayMerchant merchant = new PayMerchant();
        merchant.setId(1L);
        merchant.setTenantId("ten-9");
        merchant.setDailyQuota(null);
        when(payMerchantMapper.selectById(1L)).thenReturn(merchant);

        PayQuotaDay ledger = new PayQuotaDay();
        ledger.setReservedAmount(new BigDecimal("5"));
        ledger.setConfirmedAmount(new BigDecimal("8"));
        when(payQuotaDayService.getToday("ten-9", PayQuotaDayService.MERCHANT, 1L)).thenReturn(ledger);

        CommonResult<PayChannelQuotaTodayResult> result = controller.quotaToday(null, 1L);

        PayChannelQuotaTodayResult data = result.getData();
        assertEquals(new BigDecimal("5"), data.getMerchant().getReservedAmount());
        assertEquals(new BigDecimal("8"), data.getMerchant().getConfirmedAmount());
        assertNull(data.getMerchant().getDailyQuota());
        assertEquals("MERCHANT", data.getMerchant().getScopeType());
        assertNull(data.getRule());
    }

    @Test
    void getTodayTreatsMissingLedgerAsZero() {
        PayRouteRule rule = new PayRouteRule();
        rule.setId(2L);
        rule.setTenantId("-1");
        rule.setDailyQuota(new BigDecimal("50"));
        when(payRouteRuleMapper.selectById(2L)).thenReturn(rule);
        when(payQuotaDayService.getToday("-1", PayQuotaDayService.RULE, 2L)).thenReturn(null);

        PayChannelQuotaTodayResult data = controller.quotaToday(2L, null).getData();

        assertEquals(BigDecimal.ZERO, data.getRule().getReservedAmount());
        assertEquals(BigDecimal.ZERO, data.getRule().getConfirmedAmount());
        assertEquals(new BigDecimal("50"), data.getRule().getDailyQuota());
    }

    @Test
    void getTodayRequiresAtLeastOneScope() {
        assertThrows(CommonException.class, () -> controller.quotaToday(null, null));
        assertThrows(CommonException.class, () -> controller.quotaToday(null, null));
    }
}
