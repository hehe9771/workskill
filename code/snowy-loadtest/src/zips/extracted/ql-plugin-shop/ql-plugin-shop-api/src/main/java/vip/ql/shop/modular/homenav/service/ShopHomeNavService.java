/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homenav.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.homenav.entity.ShopHomeNav;
import vip.ql.shop.modular.homenav.param.ShopHomeNavAddParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavEditParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavIdParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavPageParam;

import java.util.List;

/**
 * 商城首页导航
 */
public interface ShopHomeNavService extends IService<ShopHomeNav> {

    Page<ShopHomeNav> page(ShopHomeNavPageParam pageParam);

    void add(ShopHomeNavAddParam addParam);

    void edit(ShopHomeNavEditParam editParam);

    void delete(List<ShopHomeNavIdParam> idParamList);

    ShopHomeNav detail(ShopHomeNavIdParam idParam);
}
