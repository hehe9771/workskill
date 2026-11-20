/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirstPayMethodsSupportTest {

    @Test
    void saveAllowsEmptyWhenExperienceOn() {
        assertDoesNotThrow(() -> FirstPayMethodsSupport.validateForSave(""));
        assertDoesNotThrow(() -> FirstPayMethodsSupport.validateForSave(null));
    }

    @Test
    void saveRejectsCashChannel() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> FirstPayMethodsSupport.validateForSave("WECHAT"));
        assertEquals("第一次购买禁用支付方式只能选择钱包资产", ex.getMessage());
    }

    @Test
    void saveAcceptsAssetSubset() {
        assertDoesNotThrow(() -> FirstPayMethodsSupport.validateForSave("BALANCE,VOUCHER"));
    }

    @Test
    void saveNormalizesPointsAlias() {
        assertDoesNotThrow(() -> FirstPayMethodsSupport.validateForSave("POINTS"));
    }

    @Test
    void blankListDisablesNothingUntilMarketingBansAreMerged() {
        assertEquals(List.of(), FirstPayMethodsSupport.mergeDisabled(true, "", ""));
        assertEquals(List.of("BALANCE"), FirstPayMethodsSupport.mergeDisabled(true, "", "BALANCE"));
        assertEquals(List.of("VOUCHER", "BALANCE"),
                FirstPayMethodsSupport.mergeDisabled(true, "VOUCHER", "BALANCE"));
        assertEquals(List.of("BALANCE"), FirstPayMethodsSupport.mergeDisabled(false, "VOUCHER", "BALANCE"));
    }

    @Test
    void runtimeLegacyChannelsMeanAllBanned() {
        assertEquals(FirstPayMethodsSupport.ASSET_BAN_CODES,
                FirstPayMethodsSupport.parseForRuntime("WECHAT,ALIPAY"));
    }

    @Test
    void runtimeBlankMeansAllBanned() {
        assertEquals(FirstPayMethodsSupport.ASSET_BAN_CODES,
                FirstPayMethodsSupport.parseForRuntime(null));
        assertEquals(FirstPayMethodsSupport.ASSET_BAN_CODES,
                FirstPayMethodsSupport.parseForRuntime(""));
    }

    @Test
    void runtimeSubsetKeepsListedAssets() {
        assertEquals(List.of("BALANCE"), FirstPayMethodsSupport.parseForRuntime("BALANCE"));
    }

    @Test
    void bannedOnFirstPortion() {
        assertTrue(FirstPayMethodsSupport.isBannedOnFirstPortion("BALANCE", "BALANCE"));
        assertFalse(FirstPayMethodsSupport.isBannedOnFirstPortion("BALANCE", "SUBSIDY"));
        assertFalse(FirstPayMethodsSupport.isBannedOnFirstPortion("BALANCE", "WECHAT"));
    }

    @Test
    void firstPortionRequiresCashWhenFourWalletsBanned() {
        assertTrue(FirstPayMethodsSupport.firstPortionRequiresCash(
                "BALANCE,SUBSIDY,VOUCHER,POINT,REFUND_CREDIT"));
        assertFalse(FirstPayMethodsSupport.firstPortionRequiresCash("VOUCHER"));
        assertTrue(FirstPayMethodsSupport.firstPortionRequiresCash("WECHAT"));
    }

    @Test
    void cashPayRatioUsesExplicitValue() {
        assertEquals(30, FirstPayMethodsSupport.normalizeCashPayRatio(30, true));
        assertEquals(0, FirstPayMethodsSupport.normalizeCashPayRatio(0, true));
        assertEquals(100, FirstPayMethodsSupport.normalizeCashPayRatio(null, true));
        assertEquals(0, FirstPayMethodsSupport.normalizeCashPayRatio(null, false));
    }

    @Test
    void cashPayRatioRejectsOutOfRange() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> FirstPayMethodsSupport.normalizeCashPayRatio(101, true));
        assertEquals("体验单现金支付比例须为0到100", ex.getMessage());
    }

    @Test
    void assetDisplayName() {
        assertEquals("余额", FirstPayMethodsSupport.assetDisplayName("BALANCE"));
        assertEquals("复购券", FirstPayMethodsSupport.assetDisplayName("VOUCHER"));
        assertEquals("积分", FirstPayMethodsSupport.assetDisplayName("POINTS"));
        assertEquals("退款金", FirstPayMethodsSupport.assetDisplayName("REFUND_CREDIT"));
    }
}
