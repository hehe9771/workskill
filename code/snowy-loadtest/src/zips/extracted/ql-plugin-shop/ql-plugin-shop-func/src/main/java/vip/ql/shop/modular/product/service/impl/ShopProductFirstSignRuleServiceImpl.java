/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.shop.core.ShopSerialIdUtil;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;
import vip.ql.shop.modular.product.mapper.ShopProductFirstSignRuleMapper;
import vip.ql.shop.modular.product.service.ShopProductFirstSignRuleService;
import vip.ql.shop.modular.product.util.ShopProductFirstSignRuleSupport;

import java.util.List;

/**
 * 商城商品首次签到规则服务实现
 *
 * @author lyq
 */
@Service
public class ShopProductFirstSignRuleServiceImpl
        extends ServiceImpl<ShopProductFirstSignRuleMapper, ShopProductFirstSignRule>
        implements ShopProductFirstSignRuleService {

    /**
     * 先校验再整表替换：软删旧档位后按序号重插，ID 走顺序号避免撞软删主键。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void replaceRules(Long productId, String unified, int times, List<ShopProductFirstSignRule> rows) {
        List<ShopProductFirstSignRule> prepared =
                ShopProductFirstSignRuleSupport.prepareReplaceRows(productId, unified, times, rows);
        clearByProductId(productId);
        for (ShopProductFirstSignRule row : prepared) {
            row.setId(ShopSerialIdUtil.nextSerialId(this));
            this.save(row);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clearByProductId(Long productId) {
        this.remove(new LambdaQueryWrapper<ShopProductFirstSignRule>()
                .eq(ShopProductFirstSignRule::getProductId, productId));
    }

    @Override
    public List<ShopProductFirstSignRule> listByProductId(Long productId) {
        return this.list(new LambdaQueryWrapper<ShopProductFirstSignRule>()
                .eq(ShopProductFirstSignRule::getProductId, productId)
                .orderByAsc(ShopProductFirstSignRule::getExperienceSeq)
                .orderByAsc(ShopProductFirstSignRule::getSortCode)
                .orderByAsc(ShopProductFirstSignRule::getId));
    }

    /** 空 id 列表直接返回，避免 in () 把 SQL 打挂。 */
    @Override
    public List<ShopProductFirstSignRule> listByProductIds(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<ShopProductFirstSignRule>()
                .in(ShopProductFirstSignRule::getProductId, productIds)
                .orderByAsc(ShopProductFirstSignRule::getExperienceSeq)
                .orderByAsc(ShopProductFirstSignRule::getSortCode)
                .orderByAsc(ShopProductFirstSignRule::getId));
    }
}
