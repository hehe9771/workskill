/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import vip.ql.marketing.modular.group.entity.MarketingGroupActivity;
import vip.ql.marketing.modular.group.entity.MarketingGroupParticipant;
import vip.ql.marketing.modular.group.entity.MarketingGroupRecord;
import vip.ql.marketing.modular.group.entity.MarketingGroupSku;
import vip.ql.marketing.modular.group.mapper.MarketingGroupActivityMapper;
import vip.ql.marketing.modular.group.mapper.MarketingGroupParticipantMapper;
import vip.ql.marketing.modular.group.mapper.MarketingGroupRecordMapper;
import vip.ql.marketing.modular.group.param.*;
import vip.ql.marketing.modular.group.result.MarketingGroupStatisticsResult;
import vip.ql.marketing.modular.group.service.MarketingGroupActivityService;
import vip.ql.marketing.modular.group.service.MarketingGroupSkuService;
import vip.ql.member.api.MemberProfileApi;

import java.math.BigDecimal;
import java.util.*;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 营销拼团活动服务实现
 *
 * @author lyq
 */
@Service
public class MarketingGroupActivityServiceImpl extends ServiceImpl<MarketingGroupActivityMapper, MarketingGroupActivity>
        implements MarketingGroupActivityService {

    private static final String SOURCE_SHOP = "SHOP";
    private static final String YES = "YES";
    private static final String LISTING_ON = "ON";

    @Resource
    private MarketingGroupSkuService marketingGroupSkuService;

    @Resource
    private MarketingGroupRecordMapper marketingGroupRecordMapper;

    @Resource
    private MarketingGroupParticipantMapper marketingGroupParticipantMapper;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public Page<MarketingGroupActivity> page(MarketingGroupActivityPageParam param) {
        QueryWrapper<MarketingGroupActivity> queryWrapper = new QueryWrapper<MarketingGroupActivity>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getListingStatus())) {
            queryWrapper.lambda().eq(MarketingGroupActivity::getListingStatus, param.getListingStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            String searchKey = param.getSearchKey();
            queryWrapper.lambda().and(w -> {
                w.like(MarketingGroupActivity::getGroupName, searchKey);
                if (searchKey.matches("^[0-9]+$")) {
                    w.or().eq(MarketingGroupActivity::getId, searchKey);
                }
            });
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(MarketingGroupActivity::getCreateTime);
        }
        if (ObjectUtil.isNotEmpty(param.getActivityStatus())) {
            Date now = new Date();
            if ("NOT_STARTED".equals(param.getActivityStatus())) {
                queryWrapper.lambda().gt(MarketingGroupActivity::getActivityStartTime, now);
            } else if ("ENDED".equals(param.getActivityStatus())) {
                queryWrapper.lambda().lt(MarketingGroupActivity::getActivityEndTime, now);
            } else if ("IN_PROGRESS".equals(param.getActivityStatus())) {
                queryWrapper.lambda().le(MarketingGroupActivity::getActivityStartTime, now)
                        .ge(MarketingGroupActivity::getActivityEndTime, now);
            }
        }
        Page<MarketingGroupActivity> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        Date now = new Date();
        page.getRecords().forEach(record ->
                record.setActivityStatus(resolveActivityStatus(record.getActivityStartTime(), record.getActivityEndTime(), now)));
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingGroupActivityAddParam param) {
        MarketingGroupActivity entity = buildEntity(param);
        entity.setParticipantCount(0);
        entity.setSuccessGroupCount(0);
        this.save(entity);
        saveSkuList(entity.getId(), param.getSkuList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingGroupActivityEditParam param) {
        MarketingGroupActivity entity = this.queryEntity(param.getId());
        MarketingGroupActivity updated = buildEntity(param);
        updated.setId(entity.getId());
        updated.setParticipantCount(entity.getParticipantCount());
        updated.setSuccessGroupCount(entity.getSuccessGroupCount());
        if (updated.getTotalLimit() != null && entity.getParticipantCount() != null) {
            updated.setRemainLimit(Math.max(updated.getTotalLimit() - entity.getParticipantCount(), 0));
        }
        this.updateById(updated);
        marketingGroupSkuService.remove(new LambdaQueryWrapper<MarketingGroupSku>()
                .eq(MarketingGroupSku::getActivityId, entity.getId()));
        saveSkuList(entity.getId(), param.getSkuList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingGroupActivityIdParam> paramList) {
        List<Long> ids = CollStreamUtil.toList(paramList, MarketingGroupActivityIdParam::getId);
        this.removeByIds(ids);
        marketingGroupSkuService.remove(new LambdaQueryWrapper<MarketingGroupSku>()
                .in(MarketingGroupSku::getActivityId, ids));
    }

    @Override
    public MarketingGroupActivity detail(MarketingGroupActivityIdParam param) {
        MarketingGroupActivity entity = this.queryEntity(param.getId());
        fillDetail(entity);
        return entity;
    }

    /**
     * 复制拼团：人数和成团数清零，SKU 一并复制到新活动。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void copy(MarketingGroupActivityIdParam param) {
        MarketingGroupActivity source = this.queryEntity(param.getId());
        MarketingGroupActivity entity = BeanUtil.copyProperties(source, MarketingGroupActivity.class);
        entity.setGroupName(source.getGroupName() + " 复制");
        entity.setParticipantCount(0);
        entity.setSuccessGroupCount(0);
        if (entity.getTotalLimit() != null) {
            entity.setRemainLimit(entity.getTotalLimit());
        }
        entity.setCreateTime(null);
        entity.setCreateUser(null);
        entity.setUpdateTime(null);
        entity.setUpdateUser(null);
        this.save(entity);
        List<MarketingGroupSku> skuList = marketingGroupSkuService.lambdaQuery()
                .eq(MarketingGroupSku::getActivityId, source.getId()).list();
        for (MarketingGroupSku sku : skuList) {
            MarketingGroupSku copySku = BeanUtil.copyProperties(sku, MarketingGroupSku.class);
            copySku.setActivityId(entity.getId());
            copySku.setCreateTime(null);
            copySku.setCreateUser(null);
            copySku.setUpdateTime(null);
            copySku.setUpdateUser(null);
            marketingGroupSkuService.save(copySku);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void changeListingStatus(MarketingGroupChangeListingParam param) {
        MarketingGroupActivity entity = this.queryEntity(param.getId());
        entity.setListingStatus(param.getListingStatus());
        this.updateById(entity);
    }

    /**
     * 拼团统计：参与人数、开团数、成团数从记录表现算，不信活动上的冗余字段。
     */
    @Override
    public MarketingGroupStatisticsResult statistics(MarketingGroupActivityIdParam param) {
        MarketingGroupActivity activity = this.queryEntity(param.getId());
        MarketingGroupStatisticsResult result = new MarketingGroupStatisticsResult();
        result.setActivityId(activity.getId());
        result.setGroupName(activity.getGroupName());

        long participantCount = marketingGroupParticipantMapper.selectCount(
                new LambdaQueryWrapper<MarketingGroupParticipant>()
                        .eq(MarketingGroupParticipant::getActivityId, activity.getId()));
        long initiatedCount = marketingGroupRecordMapper.selectCount(
                new LambdaQueryWrapper<MarketingGroupRecord>()
                        .eq(MarketingGroupRecord::getActivityId, activity.getId()));
        long successCount = marketingGroupRecordMapper.selectCount(
                new LambdaQueryWrapper<MarketingGroupRecord>()
                        .eq(MarketingGroupRecord::getActivityId, activity.getId())
                        .eq(MarketingGroupRecord::getStatus, "SUCCESS"));
        List<MarketingGroupParticipant> participants = marketingGroupParticipantMapper.selectList(
                new LambdaQueryWrapper<MarketingGroupParticipant>()
                        .eq(MarketingGroupParticipant::getActivityId, activity.getId()));
        BigDecimal paidAmount = participants.stream()
                .map(MarketingGroupParticipant::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long payingUsers = participants.stream()
                .map(MarketingGroupParticipant::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        result.setParticipantCount((int) participantCount);
        result.setPromoterCount(0);
        result.setInitiatedGroupCount((int) initiatedCount);
        result.setSuccessGroupCount((int) successCount);
        result.setPaidOrderAmount(paidAmount);
        result.setPayingUserCount((int) payingUsers);
        return result;
    }

    @Override
    public Page<MarketingGroupRecord> recordPage(MarketingGroupRecordPageParam param) {
        QueryWrapper<MarketingGroupRecord> queryWrapper = new QueryWrapper<MarketingGroupRecord>().checkSqlInjection();
        queryWrapper.lambda().eq(MarketingGroupRecord::getActivityId, param.getActivityId());
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            queryWrapper.lambda().eq(MarketingGroupRecord::getStatus, param.getStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            queryWrapper.lambda().like(MarketingGroupRecord::getLeaderUserName, param.getSearchKey());
        }
        queryWrapper.lambda().orderByDesc(MarketingGroupRecord::getStartTime);
        return marketingGroupRecordMapper.selectPage(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Override
    public Page<MarketingGroupParticipant> participantPage(MarketingGroupParticipantPageParam param) {
        QueryWrapper<MarketingGroupParticipant> queryWrapper = new QueryWrapper<MarketingGroupParticipant>().checkSqlInjection();
        queryWrapper.lambda().eq(MarketingGroupParticipant::getActivityId, param.getActivityId());
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            String keyword = param.getSearchKey().trim();
            Long resolvedId = memberProfileApi.resolveToInternalIdLong(keyword);
            queryWrapper.lambda().and(w -> {
                w.like(MarketingGroupParticipant::getUserName, keyword)
                        .or().like(MarketingGroupParticipant::getUserPhone, keyword);
                if (resolvedId != null) {
                    w.or().eq(MarketingGroupParticipant::getUserId, resolvedId);
                } else {
                    w.or().like(MarketingGroupParticipant::getUserId, keyword);
                }
            });
        }
        queryWrapper.lambda().orderByDesc(MarketingGroupParticipant::getPayTime);
        Page<MarketingGroupParticipant> page = marketingGroupParticipantMapper.selectPage(CommonPageRequest.defaultPage(), queryWrapper);
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(page.getRecords().stream()
                .map(MarketingGroupParticipant::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet()));
        page.getRecords().forEach(row -> row.setCid(cidMap.get(row.getUserId())));
        return page;
    }

    @Override
    public MarketingGroupActivity queryEntity(Long id) {
        MarketingGroupActivity entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("拼团活动不存在，id值为：{}", id);
        }
        return entity;
    }

    private MarketingGroupActivity buildEntity(MarketingGroupActivityAddParam param) {
        validateParam(param);
        MarketingGroupActivity entity = BeanUtil.toBean(param, MarketingGroupActivity.class);
        entity.setSliderImages(joinList(param.getSliderImageList()));
        entity.setDeliveryMode(joinList(param.getDeliveryModeList()));
        if (ObjectUtil.isEmpty(entity.getUnit())) {
            entity.setUnit("件");
        }
        if (ObjectUtil.isEmpty(entity.getListingStatus())) {
            entity.setListingStatus(LISTING_ON);
        }
        if (entity.getTotalBuyLimit() == null) {
            entity.setTotalBuyLimit(1);
        }
        if (entity.getSingleBuyLimit() == null) {
            entity.setSingleBuyLimit(1);
        }
        if (entity.getVirtualFillNum() == null) {
            entity.setVirtualFillNum(0);
        }
        if (entity.getVirtualFillRate() == null) {
            entity.setVirtualFillRate(100);
        }
        if (entity.getSortCode() == null) {
            entity.setSortCode(0);
        }
        computeDisplayPrice(entity, param.getSkuList());
        computeLimit(entity, param.getSkuList());
        return entity;
    }

    private void validateParam(MarketingGroupActivityAddParam param) {
        if (SOURCE_SHOP.equals(param.getProductSource()) && param.getShopProductId() == null) {
            throw new CommonException("请选择商城商品");
        }
        if (ObjectUtil.isEmpty(param.getSkuList())) {
            throw new CommonException("请配置拼团规格");
        }
        List<MarketingGroupSkuParam> enabledSkus = param.getSkuList().stream()
                .filter(s -> YES.equals(s.getEnabled())).collect(Collectors.toList());
        if (ObjectUtil.isEmpty(enabledSkus)) {
            throw new CommonException("请至少启用一个拼团规格");
        }
        for (MarketingGroupSkuParam sku : enabledSkus) {
            if (sku.getGroupPrice() == null || sku.getGroupPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new CommonException("拼团价必须大于0");
            }
        }
        if (param.getActivityEndTime().before(param.getActivityStartTime())) {
            throw new CommonException("活动结束时间不能早于开始时间");
        }
    }

    private void saveSkuList(Long activityId, List<MarketingGroupSkuParam> skuList) {
        if (ObjectUtil.isEmpty(skuList)) {
            return;
        }
        int sort = 0;
        for (MarketingGroupSkuParam skuParam : skuList) {
            MarketingGroupSku sku = BeanUtil.toBean(skuParam, MarketingGroupSku.class);
            sku.setActivityId(activityId);
            if (ObjectUtil.isEmpty(sku.getEnabled())) {
                sku.setEnabled(YES);
            }
            if (sku.getSortCode() == null) {
                sku.setSortCode(sort++);
            }
            marketingGroupSkuService.save(sku);
        }
    }

    private void fillDetail(MarketingGroupActivity entity) {
        entity.setSliderImageList(splitList(entity.getSliderImages()));
        entity.setDeliveryModeList(splitList(entity.getDeliveryMode()));
        entity.setActivityStatus(resolveActivityStatus(entity.getActivityStartTime(), entity.getActivityEndTime(), new Date()));
        List<MarketingGroupSku> skuList = marketingGroupSkuService.lambdaQuery()
                .eq(MarketingGroupSku::getActivityId, entity.getId())
                .orderByAsc(MarketingGroupSku::getSortCode)
                .list();
        entity.setSkuList(skuList);
    }

    private void computeDisplayPrice(MarketingGroupActivity entity, List<MarketingGroupSkuParam> skuList) {
        List<MarketingGroupSkuParam> enabled = skuList.stream()
                .filter(s -> YES.equals(s.getEnabled())).collect(Collectors.toList());
        if (ObjectUtil.isEmpty(enabled)) {
            return;
        }
        entity.setRegularPrice(enabled.stream().map(MarketingGroupSkuParam::getRegularPrice)
                .filter(Objects::nonNull).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
        entity.setGroupPrice(enabled.stream().map(MarketingGroupSkuParam::getGroupPrice)
                .filter(Objects::nonNull).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
        if (StrUtil.isBlank(entity.getMainImage())) {
            entity.setMainImage(enabled.stream().map(MarketingGroupSkuParam::getSkuImage)
                    .filter(Objects::nonNull).findFirst().orElse(null));
        }
    }

    private void computeLimit(MarketingGroupActivity entity, List<MarketingGroupSkuParam> skuList) {
        int total = skuList.stream()
                .filter(s -> YES.equals(s.getEnabled()) && s.getLimitCount() != null)
                .mapToInt(MarketingGroupSkuParam::getLimitCount)
                .sum();
        if (total > 0) {
            entity.setTotalLimit(total);
            entity.setRemainLimit(total);
        }
    }

    private String resolveActivityStatus(Date start, Date end, Date now) {
        if (start != null && now.before(start)) {
            return "NOT_STARTED";
        }
        if (end != null && now.after(end)) {
            return "ENDED";
        }
        return "IN_PROGRESS";
    }

    private String joinList(List<String> list) {
        if (ObjectUtil.isEmpty(list)) {
            return null;
        }
        return list.stream().filter(Objects::nonNull).map(String::valueOf).distinct().collect(Collectors.joining(","));
    }

    private List<String> splitList(String str) {
        if (StrUtil.isBlank(str)) {
            return Collections.emptyList();
        }
        return Arrays.stream(str.split(",")).map(String::trim).filter(StrUtil::isNotBlank).collect(Collectors.toList());
    }
}
