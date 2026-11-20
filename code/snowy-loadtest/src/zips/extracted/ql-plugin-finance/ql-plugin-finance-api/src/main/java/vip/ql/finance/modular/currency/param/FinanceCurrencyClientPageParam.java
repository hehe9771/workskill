/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 财务CurrencyC端分页查询参数
 */
@Getter
@Setter
public class FinanceCurrencyClientPageParam {
    private Integer current;
    private Integer size;
    private String currencyCode;
}
