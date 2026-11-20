/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;
import vip.ql.marketing.modular.seckill.param.*;

import java.util.List;

/**
 * 秒杀时间段Service
 *
 * @author lyq
 **/
public interface MarketingSeckillTimeSlotService extends IService<MarketingSeckillTimeSlot> {

    Page<MarketingSeckillTimeSlot> page(MarketingSeckillTimeSlotPageParam param);

    void add(MarketingSeckillTimeSlotAddParam param);

    void edit(MarketingSeckillTimeSlotEditParam param);

    void delete(List<MarketingSeckillIdParam> paramList);

    MarketingSeckillTimeSlot detail(MarketingSeckillIdParam param);

    List<MarketingSeckillTimeSlot> listEnabled();
}
