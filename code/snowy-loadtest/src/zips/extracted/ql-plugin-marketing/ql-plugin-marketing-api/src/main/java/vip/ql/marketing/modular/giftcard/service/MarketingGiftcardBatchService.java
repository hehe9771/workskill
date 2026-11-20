/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardBatch;
import vip.ql.marketing.modular.giftcard.param.*;

import java.util.List;

/**
 * 礼品卡卡次Service
 *
 * @author lyq
 **/
public interface MarketingGiftcardBatchService extends IService<MarketingGiftcardBatch> {

    Page<MarketingGiftcardBatch> page(MarketingGiftcardBatchPageParam param);

    void add(MarketingGiftcardBatchAddParam param);

    void edit(MarketingGiftcardBatchEditParam param);

    void delete(List<MarketingGiftcardIdParam> paramList);

    List<MarketingGiftcardBatch> listAll();

    MarketingGiftcardBatch queryEntity(Long id);

    void syncBatchCounts(Long batchId);
}
