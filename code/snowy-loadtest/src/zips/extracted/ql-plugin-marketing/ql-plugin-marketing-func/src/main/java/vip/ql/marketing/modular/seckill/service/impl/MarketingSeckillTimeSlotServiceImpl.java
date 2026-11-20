/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillTimeSlotMapper;
import vip.ql.marketing.modular.seckill.param.*;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillTimeSlotService;

import java.util.List;

/**
 * 秒杀时间段Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingSeckillTimeSlotServiceImpl extends ServiceImpl<MarketingSeckillTimeSlotMapper, MarketingSeckillTimeSlot>
        implements MarketingSeckillTimeSlotService {

    private static final String STATUS_ENABLED = "ENABLED";

    @Override
    public Page<MarketingSeckillTimeSlot> page(MarketingSeckillTimeSlotPageParam param) {
        QueryWrapper<MarketingSeckillTimeSlot> queryWrapper = new QueryWrapper<MarketingSeckillTimeSlot>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            queryWrapper.lambda().eq(MarketingSeckillTimeSlot::getStatus, param.getStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            queryWrapper.lambda().like(MarketingSeckillTimeSlot::getSlotName, param.getSearchKey());
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(MarketingSeckillTimeSlot::getSortCode)
                    .orderByDesc(MarketingSeckillTimeSlot::getCreateTime);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingSeckillTimeSlotAddParam param) {
        MarketingSeckillTimeSlot entity = buildEntity(param);
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingSeckillTimeSlotEditParam param) {
        MarketingSeckillTimeSlot entity = this.queryEntity(param.getId());
        MarketingSeckillTimeSlot updated = buildEntity(param);
        updated.setId(entity.getId());
        this.updateById(updated);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingSeckillIdParam> paramList) {
        this.removeByIds(CollStreamUtil.toList(paramList, MarketingSeckillIdParam::getId));
    }

    @Override
    public MarketingSeckillTimeSlot detail(MarketingSeckillIdParam param) {
        return this.queryEntity(param.getId());
    }

    @Override
    public List<MarketingSeckillTimeSlot> listEnabled() {
        return this.list(new LambdaQueryWrapper<MarketingSeckillTimeSlot>()
                .eq(MarketingSeckillTimeSlot::getStatus, STATUS_ENABLED)
                .orderByAsc(MarketingSeckillTimeSlot::getSortCode)
                .orderByDesc(MarketingSeckillTimeSlot::getCreateTime));
    }

    private MarketingSeckillTimeSlot buildEntity(MarketingSeckillTimeSlotAddParam param) {
        MarketingSeckillTimeSlot entity = BeanUtil.toBean(param, MarketingSeckillTimeSlot.class);
        if (ObjectUtil.isEmpty(entity.getStatus())) {
            entity.setStatus(STATUS_ENABLED);
        }
        if (entity.getSortCode() == null) {
            entity.setSortCode(0);
        }
        return entity;
    }

    private MarketingSeckillTimeSlot queryEntity(Long id) {
        MarketingSeckillTimeSlot entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("秒杀时间段不存在，id值为：{}", id);
        }
        return entity;
    }
}
