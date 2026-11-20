/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.TagConfig;
import vip.ql.shop.modular.producttag.entity.ShopProductTag;
import vip.ql.shop.modular.producttag.param.ShopProductTagAddParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagEditParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagIdParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagPageParam;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 商品功能标签 Service
 **/
public interface ShopProductTagService extends IService<ShopProductTag> {

    Page<ShopProductTag> page(ShopProductTagPageParam pageParam);

    void add(ShopProductTagAddParam addParam);

    void edit(ShopProductTagEditParam editParam);

    void delete(List<ShopProductTagIdParam> idParamList);

    ShopProductTag detail(ShopProductTagIdParam idParam);

    ShopProductTag queryEntity(Serializable id);

    List<ShopProductTag> listEnabled();

    Map<Long, List<TagConfig>> loadEnabledTagConfigs(Collection<Long> productIds);
}
