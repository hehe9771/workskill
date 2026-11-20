/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.provider;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.finance.api.FinanceCurrencyConvertApi;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConvertService;

import java.math.BigDecimal;

/**
 * 币种换算 API 本地提供者。
 * 标记 @Primary：biz-app 同时扫到 FinanceCurrencyConvertFeign（primary=false），按类型注入时以本地实现为准。
 */
@Primary
@Component("financeCurrencyConvertApiProvider")
public class FinanceCurrencyConvertApiProvider implements FinanceCurrencyConvertApi {

    @Resource
    private FinanceCurrencyConvertService financeCurrencyConvertService;

    @Override
    public BigDecimal toCurrencyQty(String currencyCode, BigDecimal rmb) {
        return financeCurrencyConvertService.toCurrencyQty(currencyCode, rmb);
    }
}
