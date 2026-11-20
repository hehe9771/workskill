/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;
import vip.ql.shop.modular.product.service.ShopProductFirstSignRuleService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopProductServiceImplApplyFirstSignRulesTest {

    private ShopProductServiceImpl service;
    private ShopProductFirstSignRuleService ruleService;

    @BeforeEach
    void setUp() {
        service = new ShopProductServiceImpl();
        ruleService = mock(ShopProductFirstSignRuleService.class);
        ReflectionTestUtils.setField(service, "shopProductFirstSignRuleService", ruleService);
    }

    @Test
    void omittedRedPacketDoesNotClearExistingSlots() {
        ShopProduct product = product("Y", "Y", "Y");

        ReflectionTestUtils.invokeMethod(service, "applyFirstSignRules",
                product, null, "Y", 1, null);

        verify(ruleService, never()).clearByProductId(any());
        verify(ruleService, never()).replaceRules(any(), any(), anyInt(), any());
        assertEquals("Y", product.getFirstOrderRedPacket());
    }

    @Test
    void blankRedPacketDoesNotClearExistingSlots() {
        ShopProduct product = product("Y", "Y", "Y");

        ReflectionTestUtils.invokeMethod(service, "applyFirstSignRules",
                product, "  ", "Y", 1, List.of());

        verify(ruleService, never()).clearByProductId(any());
        verify(ruleService, never()).replaceRules(any(), any(), anyInt(), any());
        assertEquals("Y", product.getFirstOrderRedPacket());
    }

    @Test
    void explicitNClearsSlots() {
        ShopProduct product = product("Y", "Y", "Y");

        ReflectionTestUtils.invokeMethod(service, "applyFirstSignRules",
                product, "N", "Y", 1, null);

        verify(ruleService).clearByProductId(4003L);
        verify(ruleService, never()).replaceRules(any(), any(), anyInt(), any());
        assertEquals("N", product.getFirstOrderRedPacket());
    }

    @Test
    void experienceOffClearsSlotsEvenIfRedPacketY() {
        ShopProduct product = product("N", "Y", "Y");

        ReflectionTestUtils.invokeMethod(service, "applyFirstSignRules",
                product, "Y", "Y", 1, List.of(new ShopProductFirstSignRule()));

        verify(ruleService).clearByProductId(4003L);
        assertEquals("N", product.getFirstOrderRedPacket());
    }

    @Test
    void explicitYReplacesSlots() {
        ShopProduct product = product("Y", "Y", "N");
        ShopProductFirstSignRule row = new ShopProductFirstSignRule();
        row.setSignTimes(1);
        row.setSubsidyRatio(10);
        when(ruleService.listByProductId(4003L)).thenReturn(List.of(row));

        ReflectionTestUtils.invokeMethod(service, "applyFirstSignRules",
                product, "Y", "Y", 1, List.of(row));

        verify(ruleService, never()).clearByProductId(any());
        verify(ruleService).replaceRules(any(), any(), anyInt(), any());
        assertEquals("Y", product.getFirstOrderRedPacket());
    }

    @Test
    void firstExperienceWithCashChannelInBanListThrowsCommonException() {
        ShopProduct product = product("Y", "Y", "N");
        product.setFirstPayMethods("WECHAT");

        CommonException ex = assertThrows(CommonException.class, () -> ReflectionTestUtils.invokeMethod(service,
                "applyFirstSignRules", product, "N", "Y", 1, null));

        assertTrue(ex.getMessage().contains("第一次购买禁用支付方式只能选择钱包资产"));
    }

    @Test
    void redPacketWithMemberCommissionIsAccepted() {
        ShopProduct product = product("Y", "Y", "Y");
        product.setLotteryAccountMember("COMMISSION");
        ShopProductFirstSignRule row = new ShopProductFirstSignRule();
        row.setSignTimes(1);
        row.setSubsidyRatio(10);
        when(ruleService.listByProductId(4003L)).thenReturn(List.of(row));

        assertDoesNotThrow(() -> ReflectionTestUtils.invokeMethod(service,
                "applyFirstSignRules", product, "Y", "Y", 1, List.of(row)));
        verify(ruleService).replaceRules(any(), any(), anyInt(), any());
        assertEquals("COMMISSION", row.getLotteryAccountMember());
    }

    @Test
    void redPacketWithRowMemberCommissionKeepsCommission() {
        ShopProduct product = product("Y", "Y", "Y");
        ShopProductFirstSignRule row = new ShopProductFirstSignRule();
        row.setSignTimes(1);
        row.setSubsidyRatio(10);
        row.setLotteryAccountProvider("COMMISSION");
        row.setLotteryAccountLeader("COMMISSION");
        row.setLotteryAccountMember("COMMISSION");
        when(ruleService.listByProductId(4003L)).thenReturn(List.of(row));

        assertDoesNotThrow(() -> ReflectionTestUtils.invokeMethod(service,
                "applyFirstSignRules", product, "Y", "Y", 1, List.of(row)));
        verify(ruleService).replaceRules(any(), any(), anyInt(), any());
        assertEquals("COMMISSION", row.getLotteryAccountMember());
    }

    private static ShopProduct product(String experience, String commission, String redPacket) {
        ShopProduct product = new ShopProduct();
        product.setId(4003L);
        product.setFirstExperienceEnabled(experience);
        product.setParticipateCommission(commission);
        product.setFirstOrderRedPacket(redPacket);
        product.setFirstPayMethods("BALANCE,SUBSIDY,VOUCHER,POINT,REFUND_CREDIT");
        product.setLotteryAccountProvider("COMMISSION");
        product.setLotteryAccountLeader("SUBSIDY");
        product.setLotteryAccountMember("BALANCE");
        return product;
    }
}
