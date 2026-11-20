/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service;

import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;

import java.math.BigDecimal;

/**
 * 财务Currency换算服务
 *
 * @author lyq
 */
public interface FinanceCurrencyConvertService {

    String normalizeCode(String currencyCode);

    FinanceCurrencyConfig requireEnabled(String currencyCode);

    BigDecimal toRmb(String currencyCode, BigDecimal qty);

    BigDecimal toCurrencyQty(String currencyCode, BigDecimal rmb);
}
