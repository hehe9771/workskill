/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;

import java.util.List;

/**
 * 商城商品首次签到规则服务
 *
 * @author lyq
 */
public interface ShopProductFirstSignRuleService extends IService<ShopProductFirstSignRule> {

    void replaceRules(Long productId, String unified, int times, List<ShopProductFirstSignRule> rows);

    default void saveFirstSignRules(Long productId, String unified, int times, List<ShopProductFirstSignRule> rows) {
        replaceRules(productId, unified, times, rows);
    }

    void clearByProductId(Long productId);

    List<ShopProductFirstSignRule> listByProductId(Long productId);

    List<ShopProductFirstSignRule> listByProductIds(List<Long> productIds);
}
