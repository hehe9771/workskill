/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.api;

import java.math.BigDecimal;

public interface FinanceCurrencyConvertApi {
    BigDecimal toCurrencyQty(String currencyCode, BigDecimal rmb);
}
