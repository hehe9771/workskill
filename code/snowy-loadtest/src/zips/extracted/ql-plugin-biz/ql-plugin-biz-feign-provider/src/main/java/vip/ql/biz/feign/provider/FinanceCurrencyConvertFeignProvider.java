/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.feign.FinanceCurrencyConvertFeign;
import vip.ql.finance.api.FinanceCurrencyConvertApi;

import java.math.BigDecimal;

/**
 * 币种换算 Feign 服务端（部署于 ql-biz-app）。
 * 必须按名称注入本地 financeCurrencyConvertApiProvider：FinanceCurrencyConvertFeign 继承 FinanceCurrencyConvertApi，
 * 裸注入 FinanceCurrencyConvertApi 可能拿到 Feign 代理，形成本机自调用死循环并拖垮 Tomcat 线程池。
 *
 * @author lyq
 */
@RestController
public class FinanceCurrencyConvertFeignProvider implements FinanceCurrencyConvertFeign {

    @Resource(name = "financeCurrencyConvertApiProvider")
    private FinanceCurrencyConvertApi financeCurrencyConvertApi;

    @Override
    public BigDecimal toCurrencyQty(String currencyCode, BigDecimal rmb) {
        return financeCurrencyConvertApi.toCurrencyQty(currencyCode, rmb);
    }
}
