/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service;

import vip.ql.shop.modular.product.entity.ShopProduct;

/**
 * 将招商中心分配规则同步为商品 shop_product_alloc_rule
 *
 * @author lyq
 */
public interface ShopProductAllocRuleSyncService {

    /**
     * 校验商品分配规则配置
     */
    void validateAllocConfig(ShopProduct product);

    /**
     * 按商品配置全量同步分配规则
     */
    void syncFromProduct(ShopProduct product);
}
