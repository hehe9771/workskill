/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productimage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.product.param.ShopProductImageParam;
import vip.ql.shop.modular.productimage.entity.ShopProductImage;

import java.util.List;

/**
 * 商城商品图片服务
 *
 * @author lyq
 */
public interface ShopProductImageService extends IService<ShopProductImage> {

    void replaceByProductId(Long productId, List<ShopProductImageParam> imageList);

    List<ShopProductImage> listByProductId(Long productId);

    void removeByProductId(Long productId);

    /** 取首张主图 URL，用于同步 shop_product.main_image */
    String resolveMainImage(List<ShopProductImageParam> imageList);
}
