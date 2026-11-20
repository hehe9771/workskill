/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillActivityMapper;
import vip.ql.marketing.modular.seckill.param.*;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillActivityService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillTimeSlotService;

import java.util.*;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 秒杀活动Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingSeckillActivityServiceImpl extends ServiceImpl<MarketingSeckillActivityMapper, MarketingSeckillActivity>
        implements MarketingSeckillActivityService {

    private static final String LISTING_ON = "ON";
    private static final String NO = "NO";

    @Resource
    private MarketingSeckillTimeSlotService marketingSeckillTimeSlotService;

    @Override
    public Page<MarketingSeckillActivity> page(MarketingSeckillActivityPageParam param) {
        QueryWrapper<MarketingSeckillActivity> queryWrapper = new QueryWrapper<MarketingSeckillActivity>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getListingStatus())) {
            queryWrapper.lambda().eq(MarketingSeckillActivity::getListingStatus, param.getListingStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            String searchKey = param.getSearchKey();
            queryWrapper.lambda().and(w -> {
                w.like(MarketingSeckillActivity::getActivityName, searchKey);
                if (searchKey.matches("^[0-9]+$")) {
                    w.or().eq(MarketingSeckillActivity::getId, searchKey);
                }
            });
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(MarketingSeckillActivity::getCreateTime);
        }
        Page<MarketingSeckillActivity> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        page.getRecords().forEach(this::fillTimeSlotDisplay);
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingSeckillActivityAddParam param) {
        MarketingSeckillActivity entity = buildEntity(param);
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingSeckillActivityEditParam param) {
        MarketingSeckillActivity entity = this.queryEntity(param.getId());
        MarketingSeckillActivity updated = buildEntity(param);
        updated.setId(entity.getId());
        this.updateById(updated);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingSeckillIdParam> paramList) {
        this.removeByIds(CollStreamUtil.toList(paramList, MarketingSeckillIdParam::getId));
    }

    @Override
    public MarketingSeckillActivity detail(MarketingSeckillIdParam param) {
        MarketingSeckillActivity entity = this.queryEntity(param.getId());
        fillTimeSlotDisplay(entity);
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void changeListingStatus(MarketingSeckillChangeListingParam param) {
        MarketingSeckillActivity entity = this.queryEntity(param.getId());
        entity.setListingStatus(param.getListingStatus());
        this.updateById(entity);
    }

    private MarketingSeckillActivity buildEntity(MarketingSeckillActivityAddParam param) {
        MarketingSeckillActivity entity = BeanUtil.toBean(param, MarketingSeckillActivity.class);
        entity.setTimeSlotIds(joinIds(param.getTimeSlotIdList()));
        if (ObjectUtil.isEmpty(entity.getListingStatus())) {
            entity.setListingStatus(LISTING_ON);
        }
        if (ObjectUtil.isEmpty(entity.getIsRecommend())) {
            entity.setIsRecommend(NO);
        }
        if (entity.getDailyBuyLimit() == null) {
            entity.setDailyBuyLimit(0);
        }
        if (entity.getTotalBuyLimit() == null) {
            entity.setTotalBuyLimit(0);
        }
        if (entity.getSortCode() == null) {
            entity.setSortCode(0);
        }
        return entity;
    }

    private void fillTimeSlotDisplay(MarketingSeckillActivity record) {
        List<Long> idList = splitIds(record.getTimeSlotIds());
        record.setTimeSlotIdList(idList);
        if (ObjectUtil.isEmpty(idList)) {
            record.setTimeSlotNames("");
            return;
        }
        List<MarketingSeckillTimeSlot> slots = marketingSeckillTimeSlotService.listByIds(idList);
        Map<Long, String> nameMap = slots.stream()
                .collect(Collectors.toMap(MarketingSeckillTimeSlot::getId, MarketingSeckillTimeSlot::getSlotName, (a, b) -> a));
        String names = idList.stream()
                .map(id -> nameMap.getOrDefault(id, ""))
                .filter(Objects::nonNull)
                .collect(Collectors.joining("、"));
        record.setTimeSlotNames(names);
    }

    private MarketingSeckillActivity queryEntity(Long id) {
        MarketingSeckillActivity entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("秒杀活动不存在，id值为：{}", id);
        }
        return entity;
    }

    private String joinIds(List<Long> ids) {
        if (ObjectUtil.isEmpty(ids)) {
            return null;
        }
        return ids.stream().filter(Objects::nonNull).map(String::valueOf).distinct().collect(Collectors.joining(","));
    }

    private List<Long> splitIds(String ids) {
        if (StrUtil.isBlank(ids)) {
            return Collections.emptyList();
        }
        return Arrays.stream(ids.split(",")).map(String::trim).filter(StrUtil::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
    }
}
