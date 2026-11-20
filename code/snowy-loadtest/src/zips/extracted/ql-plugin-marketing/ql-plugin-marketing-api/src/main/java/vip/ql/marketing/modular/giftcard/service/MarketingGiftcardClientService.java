/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service;

import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardClientReceiveParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardClientVerifyParam;
import vip.ql.marketing.modular.giftcard.result.MarketingGiftcardClientReceiveResult;
import vip.ql.marketing.modular.giftcard.result.MarketingGiftcardClientVerifyResult;

/**
 * C端礼品卡Service
 *
 * @author lyq
 **/
public interface MarketingGiftcardClientService {

    MarketingGiftcardClientVerifyResult verify(MarketingGiftcardClientVerifyParam param);

    MarketingGiftcardClientReceiveResult receive(Long userId, String userName, MarketingGiftcardClientReceiveParam param);
}
