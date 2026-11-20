package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopProductProxyPayRulesTest {

    @Test
    void blankAllowDefaultsToN() {
        ShopProduct p = new ShopProduct();
        ShopProductProxyPayRules.apply(p);
        assertEquals("N", p.getAllowProxyPay());
        assertEquals("N", p.getProxyPayLottery());
        assertEquals("", p.getProxyPayRoles());
    }

    @Test
    void lotteryWithoutPayThrows() {
        ShopProduct p = new ShopProduct();
        p.setAllowProxyPay("N");
        p.setProxyPayLottery("Y");
        CommonException ex = assertThrows(CommonException.class, () -> ShopProductProxyPayRules.apply(p));
        assertTrue(ex.getMessage().contains("开启代抽前必须先允许代付"));
    }

    @Test
    void payAndLotteryYStayY() {
        ShopProduct p = new ShopProduct();
        p.setAllowProxyPay("Y");
        p.setProxyPayLottery("Y");
        ShopProductProxyPayRules.apply(p);
        assertEquals("Y", p.getAllowProxyPay());
        assertEquals("Y", p.getProxyPayLottery());
    }

    @Test
    void blankSelfPayDefaultsToY() {
        ShopProduct p = new ShopProduct();
        ShopProductProxyPayRules.apply(p);
        assertEquals("Y", p.getAllowSelfPay());
        assertTrue(ShopProductProxyPayRules.selfPayAllowed(p));
        p.setAllowSelfPay("N");
        ShopProductProxyPayRules.apply(p);
        assertEquals("N", p.getAllowSelfPay());
        assertFalse(ShopProductProxyPayRules.selfPayAllowed(p));
        p.setAllowSelfPay(null);
        assertTrue(ShopProductProxyPayRules.selfPayAllowed(p));
    }

    @Test
    void keepSelfPayWhenIncomingBlank() {
        ShopProduct p = new ShopProduct();
        p.setAllowSelfPay("Y");
        ShopProductProxyPayRules.keepSelfPayWhenAbsent(p, null, "N");
        assertEquals("N", p.getAllowSelfPay());
        p.setAllowSelfPay("Y");
        ShopProductProxyPayRules.keepSelfPayWhenAbsent(p, "Y", "N");
        assertEquals("Y", p.getAllowSelfPay());
    }

    @Test
    void isAllowedOnlyY() {
        ShopProduct p = new ShopProduct();
        p.setAllowProxyPay("Y");
        assertTrue(ShopProductProxyPayRules.isAllowed(p));
        p.setAllowProxyPay("N");
        assertFalse(ShopProductProxyPayRules.isAllowed(p));
        p.setAllowProxyPay(null);
        assertFalse(ShopProductProxyPayRules.isAllowed(p));
    }

    @Test
    void clientLotteryHiddenWhenPayOff() {
        ShopProduct p = new ShopProduct();
        p.setAllowProxyPay("N");
        p.setProxyPayLottery("Y");
        assertEquals("N", ShopProductProxyPayRules.clientLottery(p));
    }

    @Test
    void applyKeepsSelectedRolesAndCanonicalizesAllianceAlias() {
        ShopProduct p = new ShopProduct();
        p.setAllowProxyPay("Y");
        p.setProxyPayRoles(" USER, providerA ,providerB ");
        ShopProductProxyPayRules.apply(p);
        assertEquals("USER,custom_stationmaster,providerB", p.getProxyPayRoles());
    }

    @Test
    void applyClearsRolesWhenPayOff() {
        ShopProduct p = new ShopProduct();
        p.setAllowProxyPay("N");
        p.setProxyPayRoles("providerB");
        ShopProductProxyPayRules.apply(p);
        assertEquals("", p.getProxyPayRoles());
    }

    @Test
    void applyKeepsRolesWhenOnlyStagePay() {
        ShopProduct p = new ShopProduct();
        p.setAllowProxyPay("N");
        p.setAllowStagePay("Y");
        p.setProxyPayRoles("providerB");
        ShopProductProxyPayRules.apply(p);
        assertEquals("N", p.getProxyPayLottery());
        assertEquals("providerB", p.getProxyPayRoles());
    }

    @Test
    void applyClearsRolesWhenGiftEvenIfStagePay() {
        ShopProduct p = new ShopProduct();
        p.setIsGiftPackage("Y");
        p.setAllowProxyPay("N");
        p.setAllowStagePay("Y");
        p.setProxyPayRoles("providerB");
        ShopProductProxyPayRules.apply(p);
        assertEquals("", p.getProxyPayRoles());
    }

    @Test
    void blankRolesAllowAnyPayer() {
        assertTrue(ShopProductProxyPayRules.payerRoleAllowed("", Set.of()));
        assertTrue(ShopProductProxyPayRules.payerRoleAllowed((String) null, Set.of("providerB")));
    }

    @Test
    void plainUserOnlyMatchesUser() {
        assertTrue(ShopProductProxyPayRules.payerRoleAllowed("USER,providerB", Set.of()));
        assertFalse(ShopProductProxyPayRules.payerRoleAllowed("providerB", Set.of()));
        assertFalse(ShopProductProxyPayRules.payerRoleAllowed("USER", Set.of("providerB")));
    }

    @Test
    void allianceAliasMatchesStationmaster() {
        assertTrue(ShopProductProxyPayRules.payerRoleAllowed(
                "custom_stationmaster", Set.of("providerA")));
        assertFalse(ShopProductProxyPayRules.payerRoleAllowed(
                "providerB", Set.of("custom_stationmaster")));
    }

    @Test
    void payerCodesReadsRoleJsonAndFallsBackToIdentity() {
        String json = "[{\"beneficiaryCode\":\"providerA\",\"roleName\":\"盟主\"}]";
        assertEquals(Set.of("custom_stationmaster"),
                ShopProductProxyPayRules.payerCodes(json, null, null));
        assertEquals(Set.of("providerB"),
                ShopProductProxyPayRules.payerCodes(null, null, "SERVICE_PROVIDER"));
        assertTrue(ShopProductProxyPayRules.payerCodes(null, null, "MEMBER").isEmpty());
    }

    @Test
    void payerCodesDropsUnboundIdentityLeftOnProfile() {
        assertTrue(ShopProductProxyPayRules.payerCodes(
                "[]", "providerB", "SERVICE_PROVIDER").isEmpty());
        assertTrue(ShopProductProxyPayRules.payerCodes(
                "[]", "custom_stationmaster", "ALLIANCE_LEADER").isEmpty());
        String stillBound = "[{\"beneficiaryCode\":\"deliveryStation\",\"status\":\"active\"}]";
        assertEquals(Set.of("deliveryStation"),
                ShopProductProxyPayRules.payerCodes(stillBound, "providerB", "SERVICE_PROVIDER"));
        String unboundInList = "[{\"beneficiaryCode\":\"providerB\",\"status\":\"deleted\"},"
                + "{\"beneficiaryCode\":\"custom_stationmaster\",\"status\":\"active\"}]";
        assertEquals(Set.of("custom_stationmaster"),
                ShopProductProxyPayRules.payerCodes(unboundInList, "providerB", "ALLIANCE_LEADER"));
        assertFalse(ShopProductProxyPayRules.payerRoleAllowed(
                "providerB,custom_stationmaster",
                ShopProductProxyPayRules.payerCodes("[]", "providerB", "ALLIANCE_LEADER")));
    }

    @Test
    void applyKeepsProxyPayMethodsOnlyWhenProxyPayOn() {
        ShopProduct closed = new ShopProduct();
        closed.setAllowProxyPay("N");
        closed.setProxyPayMethods("BALANCE,VOUCHER");
        ShopProductProxyPayRules.apply(closed);
        assertEquals("", closed.getProxyPayMethods());

        ShopProduct open = new ShopProduct();
        open.setAllowProxyPay("Y");
        open.setProxyPayMethods(" balance , wx , nope ");
        ShopProductProxyPayRules.apply(open);
        assertEquals("BALANCE,WECHAT", open.getProxyPayMethods());
    }

    @Test
    void blankMethodsStillRejectCouponsAndListedMethodsAreWhitelist() {
        ShopProduct open = new ShopProduct();
        open.setAllowProxyPay("Y");
        ShopProductStagePayRules.StageMethods openMethods =
                ShopProductProxyPayRules.allowedMethods(List.of(open));
        assertFalse(openMethods.restricted());
        CommonException coupon = assertThrows(CommonException.class,
                () -> ShopProductProxyPayRules.assertAllowed(openMethods, null, null, null, "VOUCHER"));
        assertEquals("代付不能使用补贴券或复购券", coupon.getMessage());
        ShopProductProxyPayRules.assertAllowed(openMethods, true, "WECHAT", null, null);

        ShopProduct limited = new ShopProduct();
        limited.setAllowProxyPay("Y");
        limited.setProxyPayMethods("WECHAT,VOUCHER,BALANCE");
        ShopProductStagePayRules.StageMethods methods =
                ShopProductProxyPayRules.allowedMethods(List.of(limited));
        assertTrue(methods.restricted());
        ShopProductProxyPayRules.assertAllowed(methods, null, null, null, "VOUCHER");
        ShopProductProxyPayRules.assertAllowed(methods, true, "WECHAT", null, null);
        CommonException balance = assertThrows(CommonException.class,
                () -> ShopProductProxyPayRules.assertAllowed(methods, null, "RECHARGE_CREDIT", null, null));
        assertEquals("代付不支持该支付方式", balance.getMessage());

        ShopProduct other = new ShopProduct();
        other.setAllowProxyPay("Y");
        other.setProxyPayMethods("WECHAT,SUBSIDY");
        ShopProductStagePayRules.StageMethods both =
                ShopProductProxyPayRules.allowedMethods(List.of(limited, other));
        assertEquals(Set.of("WECHAT"), both.allowed());
    }
}
