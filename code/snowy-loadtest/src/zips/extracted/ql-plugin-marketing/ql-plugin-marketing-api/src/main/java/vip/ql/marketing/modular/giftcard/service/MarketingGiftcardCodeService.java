/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;
import vip.ql.marketing.modular.giftcard.param.*;

/**
 * 礼品卡卡密Service
 *
 * @author lyq
 **/
public interface MarketingGiftcardCodeService extends IService<MarketingGiftcardCode> {

    Page<MarketingGiftcardCode> page(MarketingGiftcardCodePageParam param);

    void generate(MarketingGiftcardCodeGenerateParam param);

    void remark(MarketingGiftcardCodeRemarkParam param);

    MarketingGiftcardCode queryEntity(Long id);
}
