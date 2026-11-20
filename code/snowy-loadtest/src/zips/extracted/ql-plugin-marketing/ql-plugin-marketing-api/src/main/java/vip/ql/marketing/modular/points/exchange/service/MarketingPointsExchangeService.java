/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.exchange.service;

import vip.ql.marketing.modular.points.exchange.param.MarketingPointsExchangeParam;
import vip.ql.marketing.modular.points.exchange.result.MarketingPointsExchangeCreateResult;
import vip.ql.marketing.modular.points.exchange.result.MarketingPointsExchangePreviewResult;
import vip.ql.order.modular.manage.entity.ShopOrder;

/**
 * 积分兑换服务
 *
 * @author lyq
 */
public interface MarketingPointsExchangeService {

    MarketingPointsExchangePreviewResult preview(Long userId, MarketingPointsExchangeParam param);

    MarketingPointsExchangeCreateResult create(Long userId, String userName, MarketingPointsExchangeParam param);

    /**
     * 取消/关单：退回已扣积分 + 释兑换库存（幂等）
     */
    void restoreOnCancel(ShopOrder order);
}
