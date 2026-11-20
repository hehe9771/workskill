/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service;

import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.List;

/**
 * 查询可入云仓的最小SKU商品目录
 * @author lyq
 */
public interface ShopCloudMinSkuCatalogService {

    /**
     * 上架且参与云仓、至少一 SKU 可作为套餐子商品的商品列表
     */
    List<ShopProduct> listCloudMinSkuProducts();
}
