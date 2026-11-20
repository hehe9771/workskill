/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.biz.feign.FinanceCurrencyConvertFeign;
import vip.ql.finance.api.FinanceCurrencyConvertApi;

import java.math.BigDecimal;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "financeCurrencyConvertApiProvider")
public class FinanceCurrencyConvertApiContextBean implements FinanceCurrencyConvertApi {

    private final FinanceCurrencyConvertFeign financeCurrencyConvertFeign;

    @Override
    public BigDecimal toCurrencyQty(String currencyCode, BigDecimal rmb) {
        return financeCurrencyConvertFeign.toCurrencyQty(currencyCode, rmb);
    }
}
