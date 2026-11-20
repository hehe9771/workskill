/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardProduct;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardProductSaveParam;

import java.util.List;

/**
 * 兑换卡商品Service
 *
 * @author lyq
 **/
public interface MarketingGiftcardProductService extends IService<MarketingGiftcardProduct> {

    List<MarketingGiftcardProduct> listByGiftcardId(Long giftcardId);

    void saveProducts(MarketingGiftcardProductSaveParam param);
}
