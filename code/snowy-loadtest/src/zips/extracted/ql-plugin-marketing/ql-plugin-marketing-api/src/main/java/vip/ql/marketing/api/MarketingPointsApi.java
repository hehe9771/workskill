/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.api;

import vip.ql.marketing.api.result.MarketingPointsPayLimitResult;
import vip.ql.order.modular.manage.entity.ShopOrder;

/**
 * 营销积分对外 API。订单等跨插件只依赖本接口，禁止直接依赖 marketing-func 实现类。
 *
 * @author lyq
 */
public interface MarketingPointsApi {

    /**
     * 积分兑换单取消/关单：退回已扣积分并释放兑换库存（幂等）。
     */
    void restoreExchangeOnCancel(ShopOrder order);

    /**
     * 积分商品现金部分的余额、充值金抵扣比例。商品不存在时两项都为空。
     */
    MarketingPointsPayLimitResult payLimit(Long pointsProductId);
}
