/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.finance.feign.result.FinanceCurrencyRateResult;

/**
 * 货币配置查询 Feign（部署于 ql-biz-app，转调已有的 FinanceCurrencyConfigService#queryByCode）。
 */
@FeignClient(name = FeignConstant.BIZ_APP, contextId = "FinanceCurrencyConfigFeign", primary = false)
public interface FinanceCurrencyConfigFeign {

    @PostMapping("/feign/finance/currencyConfig/queryByCode")
    FinanceCurrencyRateResult queryByCode(@RequestParam("currencyCode") String currencyCode);
}
