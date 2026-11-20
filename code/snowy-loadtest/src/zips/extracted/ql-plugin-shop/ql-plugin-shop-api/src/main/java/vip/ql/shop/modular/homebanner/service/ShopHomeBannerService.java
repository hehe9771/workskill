/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homebanner.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.homebanner.entity.ShopHomeBanner;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerAddParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerEditParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerIdParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerPageParam;

import java.util.List;

/**
 * 商城首页轮播
 */
public interface ShopHomeBannerService extends IService<ShopHomeBanner> {

    Page<ShopHomeBanner> page(ShopHomeBannerPageParam pageParam);

    void add(ShopHomeBannerAddParam addParam);

    void edit(ShopHomeBannerEditParam editParam);

    void delete(List<ShopHomeBannerIdParam> idParamList);

    ShopHomeBanner detail(ShopHomeBannerIdParam idParam);
}
