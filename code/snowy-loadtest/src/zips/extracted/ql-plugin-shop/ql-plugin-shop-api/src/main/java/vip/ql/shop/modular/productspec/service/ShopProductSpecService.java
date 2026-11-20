/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productspec.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.product.param.ShopProductSpecGroupParam;
import vip.ql.shop.modular.productspec.entity.ShopProductSpec;

import java.util.List;

/**
 * 商城商品规格服务
 *
 * @author lyq
 */
public interface ShopProductSpecService extends IService<ShopProductSpec> {

    void replaceByProductId(Long productId, List<ShopProductSpecGroupParam> specGroupList);

    List<ShopProductSpec> listGroupByProductId(Long productId);

    void removeByProductId(Long productId);
}
