/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.param.*;

import java.util.List;

/**
 * 秒杀商品Service
 *
 * @author lyq
 **/
public interface MarketingSeckillProductService extends IService<MarketingSeckillProduct> {

    Page<MarketingSeckillProduct> page(MarketingSeckillProductPageParam param);

    void add(MarketingSeckillProductAddParam param);

    void edit(MarketingSeckillProductEditParam param);

    void delete(List<MarketingSeckillIdParam> paramList);

    MarketingSeckillProduct detail(MarketingSeckillIdParam param);

    void changeListingStatus(MarketingSeckillChangeListingParam param);

    MarketingSeckillProduct queryEntity(Long id);
}
