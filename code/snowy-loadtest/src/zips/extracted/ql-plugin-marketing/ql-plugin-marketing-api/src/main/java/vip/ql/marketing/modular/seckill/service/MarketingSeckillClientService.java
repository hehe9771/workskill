/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillClientCreateOrderParam;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillClientProductPageParam;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillHomeZoneParam;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillHomeZoneResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillProductClientResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillTimeSlotClientResult;
import vip.ql.order.modular.client.result.ShopOrderClientCreateResult;
import vip.ql.order.modular.client.result.ShopOrderClientPreviewResult;

import java.util.List;

/**
 * C端秒杀Service
 *
 * @author lyq
 **/
public interface MarketingSeckillClientService {

    List<MarketingSeckillTimeSlotClientResult> timeSlotList();

    MarketingSeckillHomeZoneResult homeZone(MarketingSeckillHomeZoneParam param);

    Page<MarketingSeckillProductClientResult> productPage(MarketingSeckillClientProductPageParam param);

    MarketingSeckillProductClientResult productDetail(Long id);

    ShopOrderClientPreviewResult previewOrder(Long userId, MarketingSeckillClientCreateOrderParam param);

    ShopOrderClientCreateResult createOrder(Long userId, String userName, MarketingSeckillClientCreateOrderParam param);
}
