/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productperf.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.shop.core.ShopSerialIdUtil;
import vip.ql.shop.modular.productperf.entity.ShopProductPerfStep;
import vip.ql.shop.modular.productperf.mapper.ShopProductPerfStepMapper;
import vip.ql.shop.modular.productperf.param.ShopProductPerfStepParam;
import vip.ql.shop.modular.productperf.service.ShopProductPerfStepService;

import java.util.List;

/**
 * 商城商品业绩Step服务实现
 *
 * @author lyq
 */
@Service
public class ShopProductPerfStepServiceImpl
        extends ServiceImpl<ShopProductPerfStepMapper, ShopProductPerfStep>
        implements ShopProductPerfStepService {

    /** 业绩阶梯整表替换；没传 sort 用下标。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void replaceSteps(Long productId, List<ShopProductPerfStepParam> steps) {
        this.remove(new LambdaQueryWrapper<ShopProductPerfStep>()
                .eq(ShopProductPerfStep::getProductId, productId));
        if (ObjectUtil.isEmpty(steps)) {
            return;
        }
        for (int i = 0; i < steps.size(); i++) {
            ShopProductPerfStepParam param = steps.get(i);
            ShopProductPerfStep step = new ShopProductPerfStep();
            step.setId(ShopSerialIdUtil.nextSerialId(this));
            step.setProductId(productId);
            step.setSortCode(param.getSortCode() != null ? param.getSortCode() : i);
            step.setRequiredDirectPerf(param.getRequiredDirectPerf());
            step.setQuotaQty(param.getQuotaQty());
            this.save(step);
        }
    }

    @Override
    public List<ShopProductPerfStep> listByProductId(Long productId) {
        return this.list(new LambdaQueryWrapper<ShopProductPerfStep>()
                .eq(ShopProductPerfStep::getProductId, productId)
                .orderByAsc(ShopProductPerfStep::getSortCode)
                .orderByAsc(ShopProductPerfStep::getId));
    }
}
