/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productbundle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.productbundle.entity.ShopProductBundleItem;
import vip.ql.shop.modular.productbundle.param.ShopProductBundleItemParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商城商品套餐服务
 *
 * @author lyq
 */
public interface ShopProductBundleService extends IService<ShopProductBundleItem> {
    List<ShopProductBundleItem> listByBundleSkuId(Long bundleSkuId);
    void replace(Long bundleProductId, List<ShopProductBundleItemParam> items);
    BigDecimal barrelsPerBundle(Long bundleSkuId);
    int availableStock(Long bundleSkuId);
}
