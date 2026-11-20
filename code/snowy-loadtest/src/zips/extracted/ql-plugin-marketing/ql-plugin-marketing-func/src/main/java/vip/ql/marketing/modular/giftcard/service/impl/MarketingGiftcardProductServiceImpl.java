/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardProduct;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardMapper;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardProductMapper;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardProductParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardProductSaveParam;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardProductService;

import java.util.List;

/**
 * 兑换卡商品Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingGiftcardProductServiceImpl extends ServiceImpl<GiftcardProductMapper, MarketingGiftcardProduct>
        implements MarketingGiftcardProductService {

    @Resource
    private GiftcardMapper giftcardMapper;

    @Override
    public List<MarketingGiftcardProduct> listByGiftcardId(Long giftcardId) {
        return this.list(new LambdaQueryWrapper<MarketingGiftcardProduct>()
                .eq(MarketingGiftcardProduct::getGiftcardId, giftcardId)
                .orderByAsc(MarketingGiftcardProduct::getSortCode)
                .orderByAsc(MarketingGiftcardProduct::getCreateTime));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveProducts(MarketingGiftcardProductSaveParam param) {
        MarketingGiftcard giftcard = giftcardMapper.selectById(param.getGiftcardId());
        if (ObjectUtil.isEmpty(giftcard)) {
            throw new CommonException("礼品卡不存在，id值为：{}", param.getGiftcardId());
        }
        this.remove(new LambdaQueryWrapper<MarketingGiftcardProduct>()
                .eq(MarketingGiftcardProduct::getGiftcardId, param.getGiftcardId()));
        if (ObjectUtil.isEmpty(param.getProductList())) {
            return;
        }
        int sort = 0;
        for (MarketingGiftcardProductParam item : param.getProductList()) {
            MarketingGiftcardProduct entity = BeanUtil.toBean(item, MarketingGiftcardProduct.class);
            entity.setGiftcardId(param.getGiftcardId());
            if (entity.getGiftQuantity() == null) {
                entity.setGiftQuantity(1);
            }
            if (entity.getSortCode() == null) {
                entity.setSortCode(sort++);
            }
            this.save(entity);
        }
    }
}
