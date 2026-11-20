/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductAddParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductChangeListingStatusParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductClientPageParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductEditParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductIdParam;
import vip.ql.marketing.modular.points.product.param.MarketingPointsProductPageParam;
import vip.ql.marketing.modular.points.product.result.MarketingPointsProductClientResult;

import java.util.List;

/**
 * 积分兑换商品Service
 *
 * @author lyq
 */
public interface MarketingPointsProductService extends IService<MarketingPointsProduct> {

    Page<MarketingPointsProduct> page(MarketingPointsProductPageParam param);

    void add(MarketingPointsProductAddParam param);

    void edit(MarketingPointsProductEditParam param);

    void delete(List<MarketingPointsProductIdParam> paramList);

    MarketingPointsProduct detail(MarketingPointsProductIdParam param);

    void changeListingStatus(MarketingPointsProductChangeListingStatusParam param);

    MarketingPointsProduct queryEntity(Long id);

    Page<MarketingPointsProductClientResult> clientPage(MarketingPointsProductClientPageParam param);

    MarketingPointsProductClientResult clientDetail(MarketingPointsProductIdParam param);

    /**
     * 库存减1（条件：stock &gt; 0）
     *
     * @return 影响行数，0 表示库存不足
     */
    int decreaseStock(Long id);

    /**
     * 库存加1（取消/关单回补）
     *
     * @return 影响行数
     */
    int increaseStock(Long id);

    /**
     * 引用模式已兑数+1（兑换库存扣商城 SKU，不维护本表 stock）
     */
    void increaseSold(Long id);

    /**
     * 引用模式已兑数-1（取消/退款回补商城 SKU 库存，不低于 0）
     */
    void decreaseSold(Long id);
}
