/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productperf.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.productperf.entity.ShopProductPerfStep;
import vip.ql.shop.modular.productperf.param.ShopProductPerfStepParam;

import java.util.List;

/**
 * 商城商品业绩Step服务
 *
 * @author lyq
 */
public interface ShopProductPerfStepService extends IService<ShopProductPerfStep> {

    void replaceSteps(Long productId, List<ShopProductPerfStepParam> steps);

    List<ShopProductPerfStep> listByProductId(Long productId);
}
