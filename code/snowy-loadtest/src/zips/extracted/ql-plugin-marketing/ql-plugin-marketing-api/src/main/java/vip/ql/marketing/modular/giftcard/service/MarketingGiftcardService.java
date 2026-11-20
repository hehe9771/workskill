/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;
import vip.ql.marketing.modular.giftcard.param.*;

import java.util.List;

/**
 * 礼品卡Service
 *
 * @author lyq
 **/
public interface MarketingGiftcardService extends IService<MarketingGiftcard> {

    Page<MarketingGiftcard> page(MarketingGiftcardPageParam param);

    void add(MarketingGiftcardAddParam param);

    void edit(MarketingGiftcardEditParam param);

    void delete(List<MarketingGiftcardIdParam> paramList);

    MarketingGiftcard detail(MarketingGiftcardIdParam param);

    void changeStatus(MarketingGiftcardChangeStatusParam param);

    MarketingGiftcard queryEntity(Long id);
}
