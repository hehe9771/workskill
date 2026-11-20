/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.finance.api.FinanceCurrencyConvertApi;

import java.math.BigDecimal;

@FeignClient(name = FeignConstant.BIZ_APP, contextId = "FinanceCurrencyConvertFeign", primary = false)
public interface FinanceCurrencyConvertFeign extends FinanceCurrencyConvertApi {

    @Override
    @PostMapping("/feign/finance/currency/toCurrencyQty")
    BigDecimal toCurrencyQty(@RequestParam("currencyCode") String currencyCode,
                             @RequestParam("rmb") BigDecimal rmb);
}
