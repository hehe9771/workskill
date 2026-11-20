/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 积分兑换单的余额、充值金可抵上限：就是积分商品配置的余额金额和充值金金额。
 */
@Getter
@Setter
public class MarketingPointsPayLimitResult {

    /** 兑换单应付的余额金额 */
    private BigDecimal exchangeAmount;

    /** 兑换单应付的充值金金额 */
    private BigDecimal rechargeCreditAmount;
}
