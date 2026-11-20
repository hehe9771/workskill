/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.finance.feign.FinanceCurrencyConfigFeign;
import vip.ql.finance.feign.result.FinanceCurrencyRateResult;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;

/**
 * 货币配置查询 Feign 服务端（部署于 ql-biz-app，转调已有的 FinanceCurrencyConfigService#queryByCode）。
 */
@RestController
public class FinanceCurrencyConfigFeignProvider implements FinanceCurrencyConfigFeign {

    @Resource
    private FinanceCurrencyConfigService financeCurrencyConfigService;

    @Override
    public FinanceCurrencyRateResult queryByCode(String currencyCode) {
        FinanceCurrencyConfig config = financeCurrencyConfigService.queryByCode(currencyCode);
        FinanceCurrencyRateResult result = new FinanceCurrencyRateResult();
        result.setCurrencyCode(config.getCurrencyCode());
        result.setConversionRate(config.getConversionRate());
        result.setStatus(config.getStatus());
        return result;
    }
}
