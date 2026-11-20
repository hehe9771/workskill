/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.enums;

import lombok.Getter;

/**
 * 财务待结算收益来源。
 */
@Getter
public enum FinanceRevenueTypeEnum {
    SHOP_ORDER("SHOP_ORDER", "商城订单"),
    DELIVERY_ORDER("DELIVERY_ORDER", "配送订单"),
    BUSINESS_ORDER("BUSINESS_ORDER", "业务订单"),
    PROMOTION_COMMISSION("PROMOTION_COMMISSION", "推广佣金"),
    DELIVERY_FEE("DELIVERY_FEE", "配送费"),
    FIRST_ORDER_LOTTERY("FIRST_ORDER_LOTTERY", "首单抽奖");

    private final String value;
    private final String label;

    FinanceRevenueTypeEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
