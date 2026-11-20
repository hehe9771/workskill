/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.param.*;

import java.util.List;

/**
 * 秒杀活动Service
 *
 * @author lyq
 **/
public interface MarketingSeckillActivityService extends IService<MarketingSeckillActivity> {

    Page<MarketingSeckillActivity> page(MarketingSeckillActivityPageParam param);

    void add(MarketingSeckillActivityAddParam param);

    void edit(MarketingSeckillActivityEditParam param);

    void delete(List<MarketingSeckillIdParam> paramList);

    MarketingSeckillActivity detail(MarketingSeckillIdParam param);

    void changeListingStatus(MarketingSeckillChangeListingParam param);
}
