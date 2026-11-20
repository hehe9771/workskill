package vip.ql.finance.modular.dashboard.service.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinancePayMethodCashSupportTest {

    @Test
    void normalize_mapsLegacyNumericCodes() {
        assertEquals("BALANCE", FinancePayMethodCashSupport.normalize("10"));
        assertEquals("WECHAT", FinancePayMethodCashSupport.normalize("20"));
        assertEquals("ALIPAY", FinancePayMethodCashSupport.normalize("30"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("40"));
    }

    @Test
    void normalize_mapsNewCodesAndPlatformCodes() {
        assertEquals("WECHAT", FinancePayMethodCashSupport.normalize("WECHAT"));
        assertEquals("WECHAT", FinancePayMethodCashSupport.normalize("WXPAY"));
        assertEquals("WECHAT", FinancePayMethodCashSupport.normalize("LESHUA_WX"));
        assertEquals("WECHAT", FinancePayMethodCashSupport.normalize("LS_QUICK_PAY"));
        assertEquals("ALIPAY", FinancePayMethodCashSupport.normalize("ALIPAY"));
        assertEquals("ALIPAY", FinancePayMethodCashSupport.normalize("LESHUA_ALI"));
        assertEquals("ALIPAY", FinancePayMethodCashSupport.normalize("FAST_ALIPAY"));
        assertEquals("ALIPAY", FinancePayMethodCashSupport.normalize("SAOMAFU_ALI"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("UNIONPAY"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("YEEPAY"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("BOC"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("CHINAUMS"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("JOINPAY"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("ZJZF"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("SAOMAFU"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("FAST_MONEY"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("FAST_PAY"));
        assertEquals("THIRD_PARTY", FinancePayMethodCashSupport.normalize("QUICK_PAY"));
        assertEquals("BANK", FinancePayMethodCashSupport.normalize("BANK"));
        assertEquals("CASH", FinancePayMethodCashSupport.normalize("CASH"));
    }

    @Test
    void normalize_trimsAndUpperCases() {
        assertEquals("WECHAT", FinancePayMethodCashSupport.normalize(" wechat "));
        assertEquals("BALANCE", FinancePayMethodCashSupport.normalize("balance"));
        assertNull(FinancePayMethodCashSupport.normalize("  "));
        assertNull(FinancePayMethodCashSupport.normalize(null));
        assertNull(FinancePayMethodCashSupport.normalize(""));
    }

    @Test
    void isCash_balanceIsExcluded() {
        // 余额：历史数字编码 10、大写/小写 code 均不属于现金类
        assertFalse(FinancePayMethodCashSupport.isCash(FinancePayMethodCashSupport.normalize("10")));
        assertFalse(FinancePayMethodCashSupport.isCash(FinancePayMethodCashSupport.normalize("BALANCE")));
        assertFalse(FinancePayMethodCashSupport.isCash(FinancePayMethodCashSupport.normalize("balance")));
        assertFalse(FinancePayMethodCashSupport.isCash("BALANCE"));
    }

    @Test
    void isCash_internalFundsAreExcluded() {
        assertFalse(FinancePayMethodCashSupport.isCash("GIFT"));
        assertFalse(FinancePayMethodCashSupport.isCash("POINTS"));
        assertFalse(FinancePayMethodCashSupport.isCash("COUPON"));
        assertFalse(FinancePayMethodCashSupport.isCash("VOUCHER"));
        assertFalse(FinancePayMethodCashSupport.isCash("HEALTH_VOUCHER"));
        assertFalse(FinancePayMethodCashSupport.isCash("NO_PAY"));
        assertFalse(FinancePayMethodCashSupport.isCash("PROXY_PAY"));
        assertFalse(FinancePayMethodCashSupport.isCash(null));
    }

    @Test
    void isCash_configuredCurrencyCountsAsCash() {
        assertTrue(FinancePayMethodCashSupport.isCash("GOLD", java.util.Set.of("GOLD")));
        assertFalse(FinancePayMethodCashSupport.isCash("GOLD"));
    }

    @Test
    void isCash_cashMethodsAreIncluded() {
        assertTrue(FinancePayMethodCashSupport.isCash("WECHAT"));
        assertTrue(FinancePayMethodCashSupport.isCash("ALIPAY"));
        assertTrue(FinancePayMethodCashSupport.isCash("THIRD_PARTY"));
        assertTrue(FinancePayMethodCashSupport.isCash("BANK"));
        assertTrue(FinancePayMethodCashSupport.isCash("CASH"));
    }

    @Test
    void cashOrder_excludesBalance() {
        assertFalse(FinancePayMethodCashSupport.CASH_ORDER.contains("BALANCE"));
        assertEquals(5, FinancePayMethodCashSupport.CASH_ORDER.size());
    }

    @Test
    void label_mapsCashMethodsToChinese() {
        assertEquals("微信", FinancePayMethodCashSupport.label("WECHAT"));
        assertEquals("支付宝", FinancePayMethodCashSupport.label("ALIPAY"));
        assertEquals("第三方（云闪付/易宝/中银等）", FinancePayMethodCashSupport.label("THIRD_PARTY"));
        assertEquals("银行卡", FinancePayMethodCashSupport.label("BANK"));
        assertEquals("现金", FinancePayMethodCashSupport.label("CASH"));
        assertNull(FinancePayMethodCashSupport.label(null));
    }

    @Test
    void randomReduceIsNotCash() {
        assertFalse(FinancePayMethodCashSupport.isCash(FinancePayMethodCashSupport.RANDOM_REDUCE));
        assertEquals("随机立减", FinancePayMethodCashSupport.label(FinancePayMethodCashSupport.RANDOM_REDUCE));
    }
}
