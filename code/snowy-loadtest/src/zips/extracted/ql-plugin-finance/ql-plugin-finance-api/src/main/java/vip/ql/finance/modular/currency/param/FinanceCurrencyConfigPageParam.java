/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 财务Currency配置分页查询参数
 */
@Getter
@Setter
public class FinanceCurrencyConfigPageParam {
    private Integer current;
    private Integer size;
    private String currencyCode;
    private String currencyName;
    private String status;
}
