/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.support;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 从支付单上取出微信交易号，供小程序发货管理使用。
 */
public final class WxTransactionIds {

    private static final Pattern TRANSACTION_ID = Pattern.compile(
            "\"transaction_id\"\\s*:\\s*\"([0-9A-Za-z_-]{8,64})\"");

    private WxTransactionIds() {
    }

    public static String resolve(String payPlatform, String tradeNo, String notifyRaw) {
        String trade = tradeNo == null ? "" : tradeNo.trim();
        if ("WXPAY".equalsIgnoreCase(blank(payPlatform)) && !trade.isEmpty()) {
            return trade;
        }
        Matcher matcher = TRANSACTION_ID.matcher(notifyRaw == null ? "" : notifyRaw);
        if (matcher.find()) {
            return matcher.group(1);
        }
        if (trade.startsWith("420") && trade.length() >= 16) {
            return trade;
        }
        return null;
    }

    private static String blank(String value) {
        return value == null ? "" : value.trim();
    }
}
