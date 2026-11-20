/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteClientAddParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteClientPageParam;
import vip.ql.shop.modular.userfavorite.result.ShopUserFavoriteClientResult;

import java.util.List;

/**
 * 商城用户收藏C端服务
 *
 * @author lyq
 */
public interface ShopUserFavoriteClientService {

    Page<ShopUserFavoriteClientResult> page(Long userId, ShopUserFavoriteClientPageParam param);

    Long add(Long userId, ShopUserFavoriteClientAddParam param);

    void delete(Long userId, List<Long> ids);
}
