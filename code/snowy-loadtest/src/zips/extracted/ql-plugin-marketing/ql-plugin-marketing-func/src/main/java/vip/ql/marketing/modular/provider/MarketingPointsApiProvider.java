/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.provider;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import vip.ql.marketing.api.MarketingPointsApi;
import vip.ql.marketing.api.result.MarketingPointsPayLimitResult;
import vip.ql.marketing.modular.points.exchange.service.MarketingPointsExchangeService;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;
import vip.ql.marketing.modular.points.product.service.MarketingPointsProductService;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;

/**
 * 营销积分 API 实现。
 *
 * @author lyq
 */
@Service
@Primary
public class MarketingPointsApiProvider implements MarketingPointsApi {

    @Resource
    private MarketingPointsExchangeService marketingPointsExchangeService;

    @Resource
    private MarketingPointsProductService marketingPointsProductService;

    @Override
    public void restoreExchangeOnCancel(ShopOrder order) {
        marketingPointsExchangeService.restoreOnCancel(order);
    }

    /**
     * 支付抵扣上限换算（order 侧 OrderPayDeductLimit 消费）：
     * 引用模式（productId 非空）：余额上限 0（余额不参与兑换支付），充值金上限=现金金额；
     * 存量独立商品：按旧配置原样返回。
     */
    @Override
    public MarketingPointsPayLimitResult payLimit(Long pointsProductId) {
        MarketingPointsPayLimitResult result = new MarketingPointsPayLimitResult();
        if (pointsProductId == null) {
            return result;
        }
        MarketingPointsProduct product = marketingPointsProductService.getById(pointsProductId);
        if (product == null) {
            return result;
        }
        if (product.getProductId() != null) {
            result.setExchangeAmount(BigDecimal.ZERO);
            result.setRechargeCreditAmount(product.getExchangeAmount());
            return result;
        }
        result.setExchangeAmount(product.getExchangeAmount());
        result.setRechargeCreditAmount(product.getRechargeCreditAmount());
        return result;
    }
}
